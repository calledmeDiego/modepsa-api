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

import com.modepsa.modepsa_api.dto.transporte.TransporteRequestDTO;
import com.modepsa.modepsa_api.dto.transporte.TransporteResponseDTO;
import com.modepsa.modepsa_api.services.TransporteService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/transportes")
// @PreAuthorize("hasRole('ALMACENERO')")
public class TransporteController {
    private final TransporteService transporteService;

    public TransporteController(TransporteService transporteService) {
        this.transporteService = transporteService;
    }

    @GetMapping
    public ResponseEntity<List<TransporteResponseDTO>> listar() {
        return ResponseEntity.ok(transporteService.listarActivos());
    }

    @GetMapping("/{id}")
    public ResponseEntity<TransporteResponseDTO> obtener(@PathVariable Long id) {
        return ResponseEntity.ok(transporteService.obtener(id));
    }

    @PostMapping
    public ResponseEntity<TransporteResponseDTO> crear(@Valid @RequestBody TransporteRequestDTO request) {
        TransporteResponseDTO creado = transporteService.crear(request);
        return ResponseEntity.created(URI.create("/api/transportes/" + creado.id())).body(creado);
    }

    @PutMapping("/{id}")
    public ResponseEntity<TransporteResponseDTO> actualizar(@PathVariable Long id,
            @Valid @RequestBody TransporteRequestDTO request) {
        return ResponseEntity.ok(transporteService.actualizar(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> desactivar(@PathVariable Long id) {
        transporteService.desactivar(id);
        return ResponseEntity.noContent().build();
    }
}
