package com.modepsa.modepsa_api.controllers;


import java.net.URI;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.modepsa.modepsa_api.dto.articulo.ArticuloRequestDTO;
import com.modepsa.modepsa_api.dto.articulo.ArticuloResponseDTO;
import com.modepsa.modepsa_api.models.enums.TipoArticulo;
import com.modepsa.modepsa_api.services.ArticuloService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api")
public class ArticuloController {
    private final ArticuloService articuloService;

    public ArticuloController(ArticuloService articuloService) {
        this.articuloService = articuloService;
    }

    @GetMapping("/productos")
    // @PreAuthorize("hasAnyRole('VENDEDOR','ALMACENERO','ADMINISTRADOR')")
    public ResponseEntity<List<ArticuloResponseDTO>> listarProductos() {
        return ResponseEntity.ok(articuloService.listar(TipoArticulo.PRODUCTO_TERMINADO));
    }

    @GetMapping("/productos/{id}")
    // @PreAuthorize("hasAnyRole('VENDEDOR','ALMACENERO','ADMINISTRADOR')")
    public ResponseEntity<ArticuloResponseDTO> obtenerProducto(@PathVariable Long id) {
        return ResponseEntity.ok(articuloService.obtener(id, TipoArticulo.PRODUCTO_TERMINADO));
    }

    @PostMapping("/productos")
    // @PreAuthorize("hasRole('ALMACENERO')")
    public ResponseEntity<ArticuloResponseDTO> crearProducto(@Valid @RequestBody ArticuloRequestDTO request) {
        ArticuloResponseDTO creado = articuloService.crear(request, TipoArticulo.PRODUCTO_TERMINADO);
        return ResponseEntity.created(URI.create("/api/productos/" + creado.id())).body(creado);
    }

    @PutMapping("/productos/{id}")
    // @PreAuthorize("hasRole('ALMACENERO')")
    public ResponseEntity<ArticuloResponseDTO> actualizarProducto(@PathVariable Long id,
            @Valid @RequestBody ArticuloRequestDTO request) {
        return ResponseEntity.ok(articuloService.actualizar(id, request, TipoArticulo.PRODUCTO_TERMINADO));
    }

    @DeleteMapping("/productos/{id}")
    // @PreAuthorize("hasRole('ALMACENERO')")
    public ResponseEntity<Void> desactivarProducto(@PathVariable Long id) {
        articuloService.desactivar(id, TipoArticulo.PRODUCTO_TERMINADO);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/insumos")
    // @PreAuthorize("hasRole('ALMACENERO')")
    public ResponseEntity<List<ArticuloResponseDTO>> listarInsumos() {
        return ResponseEntity.ok(articuloService.listar(TipoArticulo.INSUMO));
    }

    @PostMapping("/insumos")
    // @PreAuthorize("hasRole('ALMACENERO')")
    public ResponseEntity<ArticuloResponseDTO> crearInsumo(@Valid @RequestBody ArticuloRequestDTO request) {
        ArticuloResponseDTO creado = articuloService.crear(request, TipoArticulo.INSUMO);
        return ResponseEntity.created(URI.create("/api/insumos/" + creado.id())).body(creado);
    }

    @GetMapping("/insumos/{id}")
    // @PreAuthorize("hasRole('ALMACENERO')")
    public ResponseEntity<ArticuloResponseDTO> obtenerInsumo(@PathVariable Long id) {
        return ResponseEntity.ok(articuloService.obtener(id, TipoArticulo.INSUMO));
    }

    @PutMapping("/insumos/{id}")
    // @PreAuthorize("hasRole('ALMACENERO')")
    public ResponseEntity<ArticuloResponseDTO> actualizarInsumo(@PathVariable Long id,
            @Valid @RequestBody ArticuloRequestDTO request) {
        return ResponseEntity.ok(articuloService.actualizar(id, request, TipoArticulo.INSUMO));
    }

    @DeleteMapping("/insumos/{id}")
    // @PreAuthorize("hasRole('ALMACENERO')")
    public ResponseEntity<Void> desactivarInsumo(@PathVariable Long id) {
        articuloService.desactivar(id, TipoArticulo.INSUMO);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/materias-primas")
    // @PreAuthorize("hasRole('ALMACENERO')")
    public ResponseEntity<List<ArticuloResponseDTO>> listarMateriasPrimas() {
        return ResponseEntity.ok(articuloService.listar(TipoArticulo.MATERIA_PRIMA));
    }

    @PostMapping("/materias-primas")
    // @PreAuthorize("hasRole('ALMACENERO')")
    public ResponseEntity<ArticuloResponseDTO> crearMateriaPrima(@Valid @RequestBody ArticuloRequestDTO request) {
        ArticuloResponseDTO creado = articuloService.crear(request, TipoArticulo.MATERIA_PRIMA);
        return ResponseEntity.created(URI.create("/api/materias-primas/" + creado.id())).body(creado);
    }

    @GetMapping("/materias-primas/{id}")
    // @PreAuthorize("hasRole('ALMACENERO')")
    public ResponseEntity<ArticuloResponseDTO> obtenerMateriaPrima(@PathVariable Long id) {
        return ResponseEntity.ok(articuloService.obtener(id, TipoArticulo.MATERIA_PRIMA));
    }

    @PutMapping("/materias-primas/{id}")
    // @PreAuthorize("hasRole('ALMACENERO')")
    public ResponseEntity<ArticuloResponseDTO> actualizarMateriaPrima(@PathVariable Long id,
            @Valid @RequestBody ArticuloRequestDTO request) {
        return ResponseEntity.ok(articuloService.actualizar(id, request, TipoArticulo.MATERIA_PRIMA));
    }

    @DeleteMapping("/materias-primas/{id}")
    // @PreAuthorize("hasRole('ALMACENERO')")
    public ResponseEntity<Void> desactivarMateriaPrima(@PathVariable Long id) {
        articuloService.desactivar(id, TipoArticulo.MATERIA_PRIMA);
        return ResponseEntity.noContent().build();
    }
}
