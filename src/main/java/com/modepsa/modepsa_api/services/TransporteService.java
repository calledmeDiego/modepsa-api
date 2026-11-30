package com.modepsa.modepsa_api.services;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.modepsa.modepsa_api.dto.transporte.TransporteRequestDTO;
import com.modepsa.modepsa_api.dto.transporte.TransporteResponseDTO;
import com.modepsa.modepsa_api.models.Estado;
import com.modepsa.modepsa_api.models.Transporte;
import com.modepsa.modepsa_api.repository.TransporteRepository;


@Service 
@Transactional 
public class TransporteService {
    private final TransporteRepository transporteRepository;

    public TransporteService(TransporteRepository transporteRepository) {
        this.transporteRepository = transporteRepository;
    }

    @Transactional(readOnly = true)
    public List<TransporteResponseDTO> listarActivos() {
        return transporteRepository.findByEstadoOrderByPlaca(Estado.ACTIVO).stream()
                .map(TransporteResponseDTO::fromEntity).toList();
    }

    public TransporteResponseDTO crear(TransporteRequestDTO request) {
        String placa = normalizarPlaca(request.placa());
        if (transporteRepository.existsByPlacaIgnoreCase(placa)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe un transporte con esa placa.");
        }
        Transporte transporte = new Transporte();
        copiar(request, transporte);
        return TransporteResponseDTO.fromEntity(transporteRepository.save(transporte));
    }

    @Transactional(readOnly = true)
    public TransporteResponseDTO obtener(Long id) {
        return TransporteResponseDTO.fromEntity(buscarActivo(id));
    }

    public TransporteResponseDTO actualizar(Long id, TransporteRequestDTO request) {
        Transporte transporte = buscarActivo(id);
        String placa = normalizarPlaca(request.placa());
        if (transporteRepository.existsByPlacaIgnoreCaseAndIdNot(placa, id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe un transporte con esa placa.");
        }
        copiar(request, transporte);
        return TransporteResponseDTO.fromEntity(transporte);
    }

    public void desactivar(Long id) {
        buscarActivo(id).setEstado(Estado.INACTIVO);
    }

    @Transactional(readOnly = true)
    public Transporte buscarActivo(Long id) {
        Transporte transporte = transporteRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Transporte no encontrado."));
        if (transporte.getEstado() != Estado.ACTIVO) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Transporte no encontrado.");
        }
        return transporte;
    }

    private void copiar(TransporteRequestDTO request, Transporte transporte) {
        transporte.setPlaca(normalizarPlaca(request.placa()));
        transporte.setTipo(request.tipo().trim());
    }

    private String normalizarPlaca(String placa) {
        return placa.trim().toUpperCase(java.util.Locale.ROOT);
    }
}
