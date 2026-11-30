package com.modepsa.modepsa_api.services;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.modepsa.modepsa_api.dto.inventario.InventarioRequestDTO;
import com.modepsa.modepsa_api.dto.inventario.InventarioResponseDTO;
import com.modepsa.modepsa_api.dto.inventario.MovimientoInventarioRequestDTO;
import com.modepsa.modepsa_api.dto.inventario.MovimientoInventarioResponseDTO;
import com.modepsa.modepsa_api.dto.inventario.StockMinimoRequestDTO;

import com.modepsa.modepsa_api.models.Articulo;
import com.modepsa.modepsa_api.models.Estado;
import com.modepsa.modepsa_api.models.Inventario;
import com.modepsa.modepsa_api.models.MovimientoInventario;
import com.modepsa.modepsa_api.models.Sucursal;
import com.modepsa.modepsa_api.models.enums.TipoArticulo;
import com.modepsa.modepsa_api.models.enums.TipoMovimientoInventario;
import com.modepsa.modepsa_api.models.Usuario;
import com.modepsa.modepsa_api.repository.ArticuloRepository;
import com.modepsa.modepsa_api.repository.InventarioRepository;
import com.modepsa.modepsa_api.repository.MovimientoInventarioRepository;
import com.modepsa.modepsa_api.repository.SucursalRepository;

@Service
@Transactional
public class InventarioService {
    private final InventarioRepository inventarioRepository;
    private final MovimientoInventarioRepository movimientoRepository;
    private final SucursalRepository sucursalRepository;
    private final ArticuloRepository articuloRepository;
    private final UsuarioActualService usuarioActualService;

    public InventarioService(InventarioRepository inventarioRepository, MovimientoInventarioRepository movimientoRepository,SucursalRepository sucursalRepository,
            ArticuloRepository articuloRepository, UsuarioActualService usuarioActualService) {
        this.inventarioRepository = inventarioRepository;
        this.movimientoRepository = movimientoRepository;
        this.sucursalRepository = sucursalRepository;
        this.articuloRepository = articuloRepository;
        this.usuarioActualService = usuarioActualService;
    }

    @Transactional(readOnly = true)
    public List<InventarioResponseDTO> listar(Long sucursalId, Long articuloId) {
        Usuario actual = usuarioActualService.obtener();
        if (actual.getRol().name().equals("ALMACENERO")) {
            if (actual.getSucursal() == null) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "El usuario no tiene sucursal asignada.");
            }
            if (sucursalId != null && !sucursalId.equals(actual.getSucursal().getId())) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Solo puede consultar el inventario de su sucursal.");
            }
            sucursalId = actual.getSucursal().getId();
        }
        List<Inventario> registros;
        if (sucursalId != null && articuloId != null) {
            registros = inventarioRepository.findBySucursalIdAndArticuloId(sucursalId, articuloId).stream().toList();
        } else if (sucursalId != null) {
            registros = inventarioRepository.findBySucursalIdOrderByArticuloNombre(sucursalId);
        } else if (articuloId != null) {
            registros = inventarioRepository.findByArticuloIdOrderBySucursalNombre(articuloId);
        } else {
            registros = inventarioRepository.findAll();
        }
        if (esVendedor()) {
            registros = registros.stream()
                    .filter(inventario -> inventario.getArticulo().getTipo() == TipoArticulo.PRODUCTO_TERMINADO
                            && inventario.getArticulo().getEstado() == Estado.ACTIVO
                            && inventario.getSucursal().getEstado() == Estado.ACTIVO)
                    .toList();
        }
        return registros.stream().map(InventarioResponseDTO::fromEntity).toList();
    }

    @Transactional(readOnly = true)
    public List<InventarioResponseDTO> alertas() {
        Long sucursalId = usuarioActualService.obtener().getSucursal().getId();
        return inventarioRepository.findBySucursalIdOrderByArticuloNombre(sucursalId).stream()
                .filter(inventario -> inventario.getArticulo().getEstado() == Estado.ACTIVO)
                .filter(inventario -> inventario.getStockFisico().subtract(inventario.getStockReservado())
                        .compareTo(inventario.getStockMinimo()) <= 0)
                .map(InventarioResponseDTO::fromEntity).toList();
    }

    public InventarioResponseDTO crear(InventarioRequestDTO request) {
        Usuario usuario = usuarioActualService.obtener();
        if (usuario.getSucursal() == null || !usuario.getSucursal().getId().equals(request.sucursalId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Solo puede registrar inventario en su sucursal.");
        }
        Sucursal sucursal = sucursalRepository.findById(request.sucursalId())
                .filter(value -> value.getEstado() == Estado.ACTIVO)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "La sucursal no existe o está inactiva."));
        Articulo articulo = articuloRepository.findById(request.articuloId())
                .filter(value -> value.getEstado() == Estado.ACTIVO)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "El artículo no existe o está inactivo."));
        if (inventarioRepository.findBySucursalIdAndArticuloId(sucursal.getId(), articulo.getId()).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe inventario para ese artículo y sucursal.");
        }
        Inventario inventario = new Inventario();
        inventario.setSucursal(sucursal);
        inventario.setArticulo(articulo);
        inventario.setStockFisico(normalizar(request.stockFisico()));
        inventario.setStockReservado(BigDecimal.ZERO);
        inventario.setStockMinimo(normalizar(request.stockMinimo()));
        inventario = inventarioRepository.save(inventario);
        if (inventario.getStockFisico().signum() > 0) {
            registrarMovimiento(inventario, TipoMovimientoInventario.SALDO_INICIAL, inventario.getStockFisico(),
                    "Saldo inicial", usuario, BigDecimal.ZERO, BigDecimal.ZERO,
                    inventario.getStockFisico(), BigDecimal.ZERO);
        }
        return InventarioResponseDTO.fromEntity(inventario);
    }

    public InventarioResponseDTO actualizarStockMinimo(Long id, StockMinimoRequestDTO request) {
        Inventario inventario = bloquear(id);
        verificarSucursal(inventario);
        inventario.setStockMinimo(normalizar(request.stockMinimo()));
        return InventarioResponseDTO.fromEntity(inventario);
    }

    public MovimientoInventarioResponseDTO registrarMovimiento(Long id, MovimientoInventarioRequestDTO request) {
        Inventario inventario = bloquear(id);
        verificarSucursal(inventario);
        if (request.tipo() != TipoMovimientoInventario.ENTRADA
                && request.tipo() != TipoMovimientoInventario.AJUSTE_SALIDA) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Los movimientos RESERVA_VENTA y DESPACHO se generan desde ventas y despachos.");
        }
        BigDecimal cantidad = normalizar(request.cantidad());
        BigDecimal fisicoAnterior = inventario.getStockFisico();
        BigDecimal reservadoAnterior = inventario.getStockReservado();
        BigDecimal fisicoNuevo = request.tipo() == TipoMovimientoInventario.ENTRADA
                ? fisicoAnterior.add(cantidad) : fisicoAnterior.subtract(cantidad);
        if (fisicoNuevo.signum() < 0 || fisicoNuevo.compareTo(reservadoAnterior) < 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "El movimiento dejaría el stock por debajo de cero o del stock reservado.");
        }
        inventario.setStockFisico(fisicoNuevo);
        MovimientoInventario movimiento = registrarMovimiento(inventario, request.tipo(), cantidad,
                request.motivo().trim(), usuarioActualService.obtener(), fisicoAnterior, reservadoAnterior,
                fisicoNuevo, reservadoAnterior);
        return MovimientoInventarioResponseDTO.fromEntity(movimiento);
    }

    @Transactional(readOnly = true)
    public List<MovimientoInventarioResponseDTO> listarMovimientos(Long inventarioId) {
        verificarSucursal(bloquear(inventarioId));
        return movimientoRepository.findByInventarioIdOrderByFechaHoraDesc(inventarioId).stream()
                .map(MovimientoInventarioResponseDTO::fromEntity).toList();
    }

    @Transactional(readOnly = true)
    public InventarioResponseDTO obtener(Long id) {
        return InventarioResponseDTO.fromEntity(verificarSucursal(bloquear(id)));
    }

    @Transactional(readOnly = true)
    public Inventario buscarPorSucursalYArticulo(Long sucursalId, Long articuloId) {
        return inventarioRepository.findBySucursalIdAndArticuloId(sucursalId, articuloId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.CONFLICT,
                        "No hay inventario registrado para el producto en esta sucursal."));
    }

    public Inventario bloquear(Long id) {
        return inventarioRepository.bloquearPorId(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Inventario no encontrado."));
    }

    public MovimientoInventario registrarMovimientoInterno(Inventario inventario, TipoMovimientoInventario tipo,
            BigDecimal cantidad, String motivo, Usuario usuario, BigDecimal fisicoAnterior,
            BigDecimal reservadoAnterior, BigDecimal fisicoNuevo, BigDecimal reservadoNuevo) {
        return registrarMovimiento(inventario, tipo, cantidad, motivo, usuario, fisicoAnterior, reservadoAnterior,
                fisicoNuevo, reservadoNuevo);
    }

    private MovimientoInventario registrarMovimiento(Inventario inventario, TipoMovimientoInventario tipo,
            BigDecimal cantidad, String motivo, Usuario usuario, BigDecimal fisicoAnterior,
            BigDecimal reservadoAnterior, BigDecimal fisicoNuevo, BigDecimal reservadoNuevo) {
        MovimientoInventario movimiento = new MovimientoInventario();
        movimiento.setInventario(inventario);
        movimiento.setTipo(tipo);
        movimiento.setCantidad(normalizar(cantidad));
        movimiento.setMotivo(motivo);
        movimiento.setUsuario(usuario);
        movimiento.setStockFisicoAnterior(fisicoAnterior);
        movimiento.setStockReservadoAnterior(reservadoAnterior);
        movimiento.setStockFisicoNuevo(fisicoNuevo);
        movimiento.setStockReservadoNuevo(reservadoNuevo);
        return movimientoRepository.save(movimiento);
    }

    private boolean esVendedor() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return auth != null && auth.getAuthorities().stream().anyMatch(authority -> authority.getAuthority().equals("ROLE_VENDEDOR"));
    }

    private Inventario verificarSucursal(Inventario inventario) {
        Usuario actual = usuarioActualService.obtener();
        if (actual.getRol().name().equals("ALMACENERO")
                && (actual.getSucursal() == null || !actual.getSucursal().getId().equals(inventario.getSucursal().getId()))) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Solo puede operar sobre el inventario de su sucursal.");
        }
        if (actual.getRol().name().equals("VENDEDOR")
                && inventario.getArticulo().getTipo() != TipoArticulo.PRODUCTO_TERMINADO) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Los vendedores solo pueden consultar productos terminados.");
        }
        return inventario;
    }

    private BigDecimal normalizar(BigDecimal value) {
        try {
            return value.setScale(3, java.math.RoundingMode.UNNECESSARY);
        } catch (ArithmeticException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Las cantidades admiten hasta tres decimales.");
        }
    }
}
