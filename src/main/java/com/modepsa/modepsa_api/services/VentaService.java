package com.modepsa.modepsa_api.services;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.modepsa.modepsa_api.dto.venta.DetalleVentaRequestDTO;
import com.modepsa.modepsa_api.dto.venta.VentaRequestDTO;
import com.modepsa.modepsa_api.dto.venta.VentaResponseDTO;
import com.modepsa.modepsa_api.models.Articulo;
import com.modepsa.modepsa_api.models.Cliente;
import com.modepsa.modepsa_api.models.DetalleVenta;
import com.modepsa.modepsa_api.models.Estado;
import com.modepsa.modepsa_api.models.enums.EstadoVenta;
import com.modepsa.modepsa_api.models.Inventario;
import com.modepsa.modepsa_api.models.MovimientoInventario;
import com.modepsa.modepsa_api.models.enums.TipoArticulo;
import com.modepsa.modepsa_api.models.enums.TipoMovimientoInventario;
import com.modepsa.modepsa_api.models.Usuario;
import com.modepsa.modepsa_api.models.Venta;
import com.modepsa.modepsa_api.repository.ArticuloRepository;
import com.modepsa.modepsa_api.repository.ClienteRepository;
import com.modepsa.modepsa_api.repository.InventarioRepository;
import com.modepsa.modepsa_api.repository.VentaRepository;

@Service
@Transactional
public class VentaService {
    private final VentaRepository ventaRepository;
    private final ClienteRepository clienteRepository;
    private final ArticuloRepository articuloRepository;
    private final InventarioRepository inventarioRepository;
    private final InventarioService inventarioService;
    private final UsuarioActualService usuarioActualService;

    public VentaService(VentaRepository ventaRepository, ClienteRepository clienteRepository,
            ArticuloRepository articuloRepository, InventarioRepository inventarioRepository,
            InventarioService inventarioService, UsuarioActualService usuarioActualService) {
        this.ventaRepository = ventaRepository;
        this.clienteRepository = clienteRepository;
        this.articuloRepository = articuloRepository;
        this.inventarioRepository = inventarioRepository;
        this.inventarioService = inventarioService;
        this.usuarioActualService = usuarioActualService;
    }

    public VentaResponseDTO registrar(VentaRequestDTO request) {
        Usuario vendedor = usuarioActualService.obtener();
        if (vendedor.getSucursal() == null || vendedor.getSucursal().getEstado() != Estado.ACTIVO) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "El vendedor no tiene una sucursal activa asignada.");
        }
        Cliente cliente = clienteRepository.findById(request.clienteId())
                .filter(value -> value.getEstado() == Estado.ACTIVO)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "El cliente no existe o está inactivo."));

        Map<Long, BigDecimal> cantidades = request.detalles().stream().collect(Collectors.toMap(
                DetalleVentaRequestDTO::articuloId, DetalleVentaRequestDTO::cantidad,
                BigDecimal::add, TreeMap::new));
        List<Articulo> articulos = articuloRepository.findAllById(cantidades.keySet()).stream()
                .filter(articulo -> articulo.getEstado() == Estado.ACTIVO
                        && articulo.getTipo() == TipoArticulo.PRODUCTO_TERMINADO)
                .toList();
        if (articulos.size() != cantidades.size()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Uno o más artículos no existen, están inactivos o no son productos terminados.");
        }
        Map<Long, Articulo> articuloPorId = articulos.stream().collect(Collectors.toMap(Articulo::getId, a -> a));

        List<Inventario> inventarios = inventarioRepository.bloquearPorSucursalYArticulos(
                vendedor.getSucursal().getId(), cantidades.keySet());
        if (inventarios.size() != cantidades.size()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Falta inventario de uno o más productos en la sucursal del vendedor.");
        }
        Map<Long, Inventario> inventarioPorArticulo = inventarios.stream()
                .collect(Collectors.toMap(inventario -> inventario.getArticulo().getId(), inventario -> inventario));
        for (Map.Entry<Long, BigDecimal> entry : cantidades.entrySet()) {
            Inventario inventario = inventarioPorArticulo.get(entry.getKey());
            BigDecimal disponible = inventario.getStockFisico().subtract(inventario.getStockReservado());
            if (disponible.compareTo(entry.getValue()) < 0) {
                throw new ResponseStatusException(HttpStatus.CONFLICT,
                        "Stock insuficiente para el artículo " + articuloPorId.get(entry.getKey()).getCodigo() + ".");
            }
        }

        Venta venta = new Venta();
        venta.setCliente(cliente);
        venta.setVendedor(vendedor);
        venta.setSucursal(vendedor.getSucursal());
        venta.setTipoComprobante(request.tipoComprobante());
        venta.setMetodoPago(request.metodoPago());
        venta.setEstado(EstadoVenta.PENDIENTE_DESPACHO);
        venta.setFechaHora(Instant.now());

        BigDecimal total = BigDecimal.ZERO;
        for (Map.Entry<Long, BigDecimal> entry : cantidades.entrySet()) {
            Articulo articulo = articuloPorId.get(entry.getKey());
            BigDecimal precio = articulo.getPrecioUnitario();
            if (precio == null || precio.signum() <= 0) {
                throw new ResponseStatusException(HttpStatus.CONFLICT,
                        "El artículo " + articulo.getCodigo() + " no tiene precio de venta configurado.");
            }
            BigDecimal subtotal = precio.multiply(entry.getValue()).setScale(2, RoundingMode.HALF_UP);
            DetalleVenta detalle = new DetalleVenta();
            detalle.setArticulo(articulo);
            detalle.setCantidad(entry.getValue().setScale(3, RoundingMode.UNNECESSARY));
            detalle.setPrecioUnitario(precio.setScale(2, RoundingMode.HALF_UP));
            detalle.setSubtotal(subtotal);
            venta.addDetalle(detalle);
            total = total.add(subtotal);
        }
        venta.setTotal(total.setScale(2, RoundingMode.HALF_UP));
        venta = ventaRepository.saveAndFlush(venta);

        for (Map.Entry<Long, BigDecimal> entry : cantidades.entrySet()) {
            Inventario inventario = inventarioPorArticulo.get(entry.getKey());
            BigDecimal fisico = inventario.getStockFisico();
            BigDecimal reservadoAnterior = inventario.getStockReservado();
            BigDecimal reservadoNuevo = reservadoAnterior.add(entry.getValue()).setScale(3, RoundingMode.UNNECESSARY);
            inventario.setStockReservado(reservadoNuevo);
            inventarioService.registrarMovimientoInterno(inventario, TipoMovimientoInventario.RESERVA_VENTA,
                    entry.getValue(), "Reserva de la venta " + venta.getId(), vendedor,
                    fisico, reservadoAnterior, fisico, reservadoNuevo);
        }
        return VentaResponseDTO.fromEntity(venta);
    }

    @Transactional(readOnly = true)
    public List<VentaResponseDTO> listar() {
        Usuario actual = usuarioActualService.obtener();
        List<Venta> ventas = actual.getRol().name().equals("ADMINISTRADOR")
                ? ventaRepository.findAll().stream().sorted((a, b) -> b.getFechaHora().compareTo(a.getFechaHora()))
                        .toList()
                : ventaRepository.findBySucursalIdOrderByFechaHoraDesc(actual.getSucursal().getId());
        return ventas.stream().map(VentaResponseDTO::fromEntity).toList();
    }

    @Transactional(readOnly = true)
    public VentaResponseDTO obtener(Long id) {
        Venta venta = ventaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Venta no encontrada."));
        Usuario actual = usuarioActualService.obtener();
        if (!actual.getRol().name().equals("ADMINISTRADOR")
                && !venta.getSucursal().getId().equals(actual.getSucursal().getId())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Venta no encontrada.");
        }
        return VentaResponseDTO.fromEntity(venta);
    }

    @Transactional(readOnly = true)
    public List<VentaResponseDTO> pendientesDeDespacho() {
        Usuario actual = usuarioActualService.obtener();
        if (actual.getSucursal() == null) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El usuario no tiene sucursal asignada.");
        }
        Long sucursalId = actual.getSucursal().getId();
        return ventaRepository.findByEstadoInOrderByFechaHoraAsc(
                List.of(EstadoVenta.PENDIENTE_DESPACHO, EstadoVenta.DESPACHO_PARCIAL)).stream()
                .filter(venta -> venta.getSucursal().getId().equals(sucursalId))
                .map(VentaResponseDTO::fromEntity).toList();
    }

    public Venta bloquear(Long id) {
        return ventaRepository.bloquearPorId(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Venta no encontrada."));
    }

}
