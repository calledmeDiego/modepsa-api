package com.modepsa.modepsa_api.dto.transporte;

import com.modepsa.modepsa_api.models.Estado;
import com.modepsa.modepsa_api.models.Transporte;

public record TransporteResponseDTO(
        Long id, String placa, String tipo, Estado estado) {
    public static TransporteResponseDTO fromEntity(Transporte transporte) {
        return new TransporteResponseDTO(transporte.getId(), transporte.getPlaca(), transporte.getTipo(),
                transporte.getEstado());
    }
}
