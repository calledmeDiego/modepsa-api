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

import com.modepsa.modepsa_api.dto.sucursal.SucursalRequestDTO;
import com.modepsa.modepsa_api.dto.sucursal.SucursalResponseDTO;
import com.modepsa.modepsa_api.services.SucursalService;

import jakarta.validation.Valid;

@RestController 
@RequestMapping("/api/sucursales")
public class SucursalController {
    private final SucursalService sucursalService;

    public SucursalController(SucursalService sucursalService) {
        this.sucursalService = sucursalService;
    }

    @GetMapping
    // @PreAuthorize("hasAnyRole('ADMINISTRADOR','ALMACENERO','VENDEDOR')")
    public ResponseEntity<List<SucursalResponseDTO>> listar() {
        return ResponseEntity.ok(sucursalService.listar());
    }


    @GetMapping("/{id}")
    // @PreAuthorize("hasAnyRole('ADMINISTRADOR','ALMACENERO','VENDEDOR')")
    public ResponseEntity<SucursalResponseDTO> obtener(@PathVariable Long id) {
        return ResponseEntity.ok(sucursalService.obtener(id));
    }

    
    @PostMapping
    // @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<SucursalResponseDTO> crear(@Valid @RequestBody SucursalRequestDTO request) {
        SucursalResponseDTO creada = sucursalService.crear(request);
        return ResponseEntity.created(URI.create("/api/sucursales/" + creada.id())).body(creada);
    }


     @PutMapping("/{id}")
    // @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<SucursalResponseDTO> actualizar(@PathVariable Long id,
            @Valid @RequestBody SucursalRequestDTO request) {
        return ResponseEntity.ok(sucursalService.actualizar(id, request));
    }


    @DeleteMapping("/{id}")
    // @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<Void> desactivar(@PathVariable Long id) {
        sucursalService.desactivar(id);
        return ResponseEntity.noContent().build();
    }
}
