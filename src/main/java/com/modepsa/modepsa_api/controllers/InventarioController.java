package com.modepsa.modepsa_api.controllers;

import java.net.URI;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.modepsa.modepsa_api.dto.inventario.InventarioRequestDTO;
import com.modepsa.modepsa_api.dto.inventario.InventarioResponseDTO;
import com.modepsa.modepsa_api.dto.inventario.MovimientoInventarioRequestDTO;
import com.modepsa.modepsa_api.dto.inventario.MovimientoInventarioResponseDTO;
import com.modepsa.modepsa_api.dto.inventario.StockMinimoRequestDTO;
import com.modepsa.modepsa_api.models.enums.TipoArticulo;
import com.modepsa.modepsa_api.services.InventarioService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/inventarios")
public class InventarioController {
    private final InventarioService inventarioService;

    public InventarioController(InventarioService inventarioService) {
        this.inventarioService = inventarioService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMINISTRADOR','ALMACENERO','VENDEDOR')")
    public ResponseEntity<List<InventarioResponseDTO>> listar(
            @RequestParam(required = false) Long sucursalId,
            @RequestParam(required = false) Long articuloId,
            @RequestParam(required = false) TipoArticulo tipo,
            @RequestParam(required = false) String q) {
        return ResponseEntity.ok(inventarioService.listar(sucursalId, articuloId, tipo, q));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR','ALMACENERO','VENDEDOR')")
    public ResponseEntity<InventarioResponseDTO> obtener(@PathVariable Long id) {
        return ResponseEntity.ok(inventarioService.obtener(id));
    }

    @GetMapping("/alertas")
    @PreAuthorize("hasRole('ALMACENERO')")
    public ResponseEntity<List<InventarioResponseDTO>> alertas() {
        return ResponseEntity.ok(inventarioService.alertas());
    }

    @PostMapping
    @PreAuthorize("hasRole('ALMACENERO')")
    public ResponseEntity<InventarioResponseDTO> crear(@Valid @RequestBody InventarioRequestDTO request) {
        InventarioResponseDTO creado = inventarioService.crear(request);
        return ResponseEntity.created(URI.create("/api/inventarios/" + creado.id())).body(creado);
    }

    @PutMapping("/{id}/stock-minimo")
    @PreAuthorize("hasRole('ALMACENERO')")
    public ResponseEntity<InventarioResponseDTO> actualizarStockMinimo(@PathVariable Long id,
            @Valid @RequestBody StockMinimoRequestDTO request) {
        return ResponseEntity.ok(inventarioService.actualizarStockMinimo(id, request));
    }

    @PostMapping("/{id}/movimientos")
    @PreAuthorize("hasRole('ALMACENERO')")
    public ResponseEntity<MovimientoInventarioResponseDTO> registrarMovimiento(@PathVariable Long id,
            @Valid @RequestBody MovimientoInventarioRequestDTO request) {
        MovimientoInventarioResponseDTO creado = inventarioService.registrarMovimiento(id, request);
        return ResponseEntity.created(URI.create("/api/inventarios/" + id + "/movimientos/" + creado.id()))
                .body(creado);
    }

    @GetMapping("/{id}/movimientos")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR','ALMACENERO')")
    public ResponseEntity<List<MovimientoInventarioResponseDTO>> listarMovimientos(@PathVariable Long id) {
        return ResponseEntity.ok(inventarioService.listarMovimientos(id));
    }
}
