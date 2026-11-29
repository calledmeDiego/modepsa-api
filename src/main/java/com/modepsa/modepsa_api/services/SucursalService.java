package com.modepsa.modepsa_api.services;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.modepsa.modepsa_api.dto.sucursal.SucursalRequestDTO;
import com.modepsa.modepsa_api.dto.sucursal.SucursalResponseDTO;
import com.modepsa.modepsa_api.models.Estado;
import com.modepsa.modepsa_api.models.Sucursal;
import com.modepsa.modepsa_api.repository.SucursalRepository;

@Service
@Transactional
public class SucursalService {
    private final SucursalRepository sucursalRepository;

    public SucursalService(SucursalRepository sucursalRepository) {
        this.sucursalRepository = sucursalRepository;
    }

    @Transactional(readOnly = true)
    public List<SucursalResponseDTO> listar() {
        return sucursalRepository.findAll().stream()
                .filter(sucursal -> sucursal.getEstado() == Estado.ACTIVO)
                .map(SucursalResponseDTO::fromEntity).toList();
    }

    @Transactional(readOnly = true)
    public SucursalResponseDTO obtener(Long id) {
        return SucursalResponseDTO.fromEntity(buscarActiva(id));
    }

    public SucursalResponseDTO crear(SucursalRequestDTO request) {
        String codigo = request.codigo().trim();
        if (sucursalRepository.existsByCodigoIgnoreCase(codigo)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe una sucursal con ese código.");
        }
        Sucursal sucursal = new Sucursal();
        copiar(request, sucursal);
        return SucursalResponseDTO.fromEntity(sucursalRepository.save(sucursal));
    }

    public SucursalResponseDTO actualizar(Long id, SucursalRequestDTO request) {
        Sucursal sucursal = buscarActiva(id);
        String codigo = request.codigo().trim();
        if (sucursalRepository.existsByCodigoIgnoreCaseAndIdNot(codigo, id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe una sucursal con ese código.");
        }
        copiar(request, sucursal);
        return SucursalResponseDTO.fromEntity(sucursal);
    }

    public void desactivar(Long id) {
        buscarActiva(id).setEstado(Estado.INACTIVO);
    }

    private Sucursal buscarActiva(Long id) {
        Sucursal sucursal = sucursalRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Sucursal no encontrada."));
        if (sucursal.getEstado() != Estado.ACTIVO) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Sucursal no encontrada.");
        }
        return sucursal;
    }

    private void copiar(SucursalRequestDTO request, Sucursal sucursal) {
        sucursal.setCodigo(request.codigo().trim());
        sucursal.setNombre(request.nombre().trim());
        sucursal.setDireccion(limpiar(request.direccion()));
    }

    private String limpiar(String valor) {
        return valor == null || valor.isBlank() ? null : valor.trim();
    }
}
