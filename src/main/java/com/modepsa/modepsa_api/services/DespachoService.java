package com.modepsa.modepsa_api.services;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.modepsa.modepsa_api.dto.despacho.DespachoRequestDTO;
import com.modepsa.modepsa_api.dto.despacho.DespachoResponseDTO;
import com.modepsa.modepsa_api.dto.despacho.DetalleDespachoRequestDTO;

import com.modepsa.modepsa_api.models.Despacho;
import com.modepsa.modepsa_api.models.DetalleDespacho;
import com.modepsa.modepsa_api.models.DetalleVenta;
import com.modepsa.modepsa_api.models.Estado;
import com.modepsa.modepsa_api.models.enums.EstadoDespacho;
import com.modepsa.modepsa_api.models.enums.EstadoVenta;
import com.modepsa.modepsa_api.models.Inventario;
import com.modepsa.modepsa_api.models.enums.TipoMovimientoInventario;
import com.modepsa.modepsa_api.models.Transporte;
import com.modepsa.modepsa_api.models.Usuario;
import com.modepsa.modepsa_api.models.Venta;
import com.modepsa.modepsa_api.repository.DespachoRepository;
import com.modepsa.modepsa_api.repository.InventarioRepository;
import com.modepsa.modepsa_api.repository.TransporteRepository;

@Service
@Transactional
public class DespachoService {
    private final DespachoRepository despachoRepository;
    private final TransporteRepository transporteRepository;
    private final InventarioRepository inventarioRepository;
    private final VentaService ventaService;
    private final InventarioService inventarioService;
    private final UsuarioActualService usuarioActualService;

    public DespachoService(DespachoRepository despachoRepository, TransporteRepository transporteRepository,
            InventarioRepository inventarioRepository, VentaService ventaService,
            InventarioService inventarioService, UsuarioActualService usuarioActualService) {
        this.despachoRepository = despachoRepository;
        this.transporteRepository = transporteRepository;
        this.inventarioRepository = inventarioRepository;
        this.ventaService = ventaService;
        this.inventarioService = inventarioService;
        this.usuarioActualService = usuarioActualService;
    }

    @Transactional(readOnly = true)
    public List<DespachoResponseDTO> listar() {
        Long sucursalId = usuarioActualService.obtener().getSucursal().getId();
        return despachoRepository.findAllByOrderByFechaCreacionDesc().stream()
                .filter(despacho -> despacho.getVenta().getSucursal().getId().equals(sucursalId))
                .map(DespachoResponseDTO::fromEntity).toList();
    }

    @Transactional(readOnly = true)
    public DespachoResponseDTO obtener(Long id) {
        Despacho despacho = despachoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Despacho no encontrado."));
        verificarSucursal(despacho.getVenta());
        return DespachoResponseDTO.fromEntity(despacho);
    }

    public DespachoResponseDTO crear(DespachoRequestDTO request) {
        Venta venta = ventaService.bloquear(request.ventaId());
        if (venta.getEstado() == EstadoVenta.ANULADA || venta.getEstado() == EstadoVenta.DESPACHADA) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "La venta ya no admite despachos.");
        }
        Usuario usuario = usuarioActualService.obtener();
        verificarSucursal(venta, usuario);
        Transporte transporte = request.transporteId() == null ? null
                : transporteRepository.findById(request.transporteId())
                        .filter(value -> value.getEstado() == Estado.ACTIVO)
                        .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST,
                                "El transporte no existe o está inactivo."));

        Map<Long, BigDecimal> cantidades = request.detalles().stream().collect(Collectors.toMap(
                DetalleDespachoRequestDTO::detalleVentaId, DetalleDespachoRequestDTO::cantidad,
                BigDecimal::add, TreeMap::new));
        Map<Long, DetalleVenta> detallePorId = venta.getDetalles().stream()
                .collect(Collectors.toMap(DetalleVenta::getId, detalle -> detalle));
        for (Map.Entry<Long, BigDecimal> entry : cantidades.entrySet()) {
            DetalleVenta detalle = detallePorId.get(entry.getKey());
            if (detalle == null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "El detalle " + entry.getKey() + " no pertenece a la venta.");
            }
            BigDecimal pendiente = detalle.getCantidad().subtract(detalle.getCantidadDespachada())
                    .subtract(detalle.getCantidadAsignadaDespacho());
            if (entry.getValue().compareTo(pendiente) > 0) {
                throw new ResponseStatusException(HttpStatus.CONFLICT,
                        "La cantidad solicitada supera lo pendiente para el artículo "
                                + detalle.getArticulo().getCodigo() + ".");
            }
        }

        Despacho despacho = new Despacho();
        despacho.setVenta(venta);
        despacho.setTransporte(transporte);
        despacho.setRegistradoPor(usuario);
        despacho.setFechaSalida(request.fechaSalida());
        for (Map.Entry<Long, BigDecimal> entry : cantidades.entrySet()) {
            DetalleVenta detalleVenta = detallePorId.get(entry.getKey());
            BigDecimal cantidad = entry.getValue().setScale(3, RoundingMode.UNNECESSARY);
            detalleVenta.setCantidadAsignadaDespacho(detalleVenta.getCantidadAsignadaDespacho().add(cantidad));
            DetalleDespacho detalleDespacho = new DetalleDespacho();
            detalleDespacho.setDetalleVenta(detalleVenta);
            detalleDespacho.setCantidad(cantidad);
            despacho.addDetalle(detalleDespacho);
        }
        return DespachoResponseDTO.fromEntity(despachoRepository.saveAndFlush(despacho));
    }

    public DespachoResponseDTO confirmar(Long id) {
        Despacho despacho = bloquear(id);
        if (despacho.getEstado() != EstadoDespacho.PENDIENTE) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Solo se puede confirmar un despacho pendiente.");
        }
        Venta venta = ventaService.bloquear(despacho.getVenta().getId());
        Usuario usuario = usuarioActualService.obtener();
        verificarSucursal(venta, usuario);
        List<Long> articuloIds = despacho.getDetalles().stream()
                .map(detalle -> detalle.getDetalleVenta().getArticulo().getId()).distinct().sorted().toList();
        List<Inventario> inventarios = inventarioRepository.bloquearPorSucursalYArticulos(
                venta.getSucursal().getId(), articuloIds);
        if (inventarios.size() != articuloIds.size()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "No se encontró todo el inventario asociado al despacho.");
        }
        Map<Long, Inventario> inventarioPorArticulo = inventarios.stream()
                .collect(Collectors.toMap(value -> value.getArticulo().getId(), value -> value));

        for (DetalleDespacho detalleDespacho : despacho.getDetalles()) {
            DetalleVenta detalleVenta = detalleDespacho.getDetalleVenta();
            BigDecimal cantidad = detalleDespacho.getCantidad();
            BigDecimal asignada = detalleVenta.getCantidadAsignadaDespacho();
            if (asignada.compareTo(cantidad) < 0) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "La cantidad del despacho ya fue liberada.");
            }
            Inventario inventario = inventarioPorArticulo.get(detalleVenta.getArticulo().getId());
            BigDecimal fisicoAnterior = inventario.getStockFisico();
            BigDecimal reservadoAnterior = inventario.getStockReservado();
            if (fisicoAnterior.compareTo(cantidad) < 0 || reservadoAnterior.compareTo(cantidad) < 0) {
                throw new ResponseStatusException(HttpStatus.CONFLICT,
                        "El inventario ya no cubre la cantidad reservada del despacho.");
            }
            BigDecimal fisicoNuevo = fisicoAnterior.subtract(cantidad);
            BigDecimal reservadoNuevo = reservadoAnterior.subtract(cantidad);
            inventario.setStockFisico(fisicoNuevo);
            inventario.setStockReservado(reservadoNuevo);
            detalleVenta.setCantidadDespachada(detalleVenta.getCantidadDespachada().add(cantidad));
            detalleVenta.setCantidadAsignadaDespacho(asignada.subtract(cantidad));
            inventarioService.registrarMovimientoInterno(inventario, TipoMovimientoInventario.DESPACHO, cantidad,
                    "Confirmación del despacho " + id, usuario, fisicoAnterior, reservadoAnterior,
                    fisicoNuevo, reservadoNuevo);
        }
        despacho.setEstado(EstadoDespacho.CONFIRMADO);
        if (despacho.getFechaSalida() == null)
            despacho.setFechaSalida(Instant.now());
        actualizarEstadoVenta(venta);
        return DespachoResponseDTO.fromEntity(despacho);
    }

    public DespachoResponseDTO cancelar(Long id) {
        Despacho despacho = bloquear(id);
        if (despacho.getEstado() != EstadoDespacho.PENDIENTE) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Solo se puede cancelar un despacho pendiente.");
        }
        Venta venta = ventaService.bloquear(despacho.getVenta().getId());
        verificarSucursal(venta, usuarioActualService.obtener());
        for (DetalleDespacho detalle : despacho.getDetalles()) {
            DetalleVenta detalleVenta = detalle.getDetalleVenta();
            BigDecimal asignada = detalleVenta.getCantidadAsignadaDespacho();
            if (asignada.compareTo(detalle.getCantidad()) < 0) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "No se pudo liberar la cantidad asignada.");
            }
            detalleVenta.setCantidadAsignadaDespacho(asignada.subtract(detalle.getCantidad()));
        }
        despacho.setEstado(EstadoDespacho.ANULADO);
        actualizarEstadoVenta(venta);
        return DespachoResponseDTO.fromEntity(despacho);
    }

    private Despacho bloquear(Long id) {
        return despachoRepository.bloquearPorId(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Despacho no encontrado."));
    }

    private void actualizarEstadoVenta(Venta venta) {
        boolean todosDespachados = venta.getDetalles().stream()
                .allMatch(detalle -> detalle.getCantidadDespachada().compareTo(detalle.getCantidad()) >= 0);
        boolean algunoDespachado = venta.getDetalles().stream()
                .anyMatch(detalle -> detalle.getCantidadDespachada().signum() > 0);
        venta.setEstado(todosDespachados ? EstadoVenta.DESPACHADA
                : algunoDespachado ? EstadoVenta.DESPACHO_PARCIAL : EstadoVenta.PENDIENTE_DESPACHO);
    }

    private void verificarSucursal(Venta venta) {
        verificarSucursal(venta, usuarioActualService.obtener());
    }

    private void verificarSucursal(Venta venta, Usuario usuario) {
        if (usuario.getSucursal() == null || !usuario.getSucursal().getId().equals(venta.getSucursal().getId())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Despacho no encontrado.");
        }
    }
}
