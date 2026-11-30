package com.modepsa.modepsa_api.controllers;

import java.net.URI;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.modepsa.modepsa_api.dto.despacho.DespachoRequestDTO;
import com.modepsa.modepsa_api.dto.despacho.DespachoResponseDTO;
import com.modepsa.modepsa_api.services.DespachoService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/despachos")
@PreAuthorize("hasRole('ALMACENERO')")
public class DespachoController {
    private final DespachoService despachoService;

    public DespachoController(DespachoService despachoService) {
        this.despachoService = despachoService;
    }

    @GetMapping
    public ResponseEntity<List<DespachoResponseDTO>> listar() {
        return ResponseEntity.ok(despachoService.listar());
    }

    @GetMapping("/{id}")
    public ResponseEntity<DespachoResponseDTO> obtener(@PathVariable Long id) {
        return ResponseEntity.ok(despachoService.obtener(id));
    }

    @PostMapping
    public ResponseEntity<DespachoResponseDTO> crear(@Valid @RequestBody DespachoRequestDTO request) {
        DespachoResponseDTO creado = despachoService.crear(request);
        return ResponseEntity.created(URI.create("/api/despachos/" + creado.id())).body(creado);
    }

    @PostMapping("/{id}/confirmar")
    public ResponseEntity<DespachoResponseDTO> confirmar(@PathVariable Long id) {
        return ResponseEntity.ok(despachoService.confirmar(id));
    }

    @PostMapping("/{id}/cancelar")
    public ResponseEntity<DespachoResponseDTO> cancelar(@PathVariable Long id) {
        return ResponseEntity.ok(despachoService.cancelar(id));
    }
}
