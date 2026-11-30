package com.modepsa.modepsa_api.dto.despacho;

import java.time.Instant;
import java.util.List;

import com.modepsa.modepsa_api.models.Despacho;
import com.modepsa.modepsa_api.models.enums.EstadoDespacho;

public record DespachoResponseDTO(Long id, Long ventaId, Long transporteId, String transportePlaca,
        Long registradoPorId, String registradoPor, EstadoDespacho estado, Instant fechaCreacion,
        Instant fechaSalida, List<DetalleDespachoResponseDTO> detalles) {
    public static DespachoResponseDTO fromEntity(Despacho despacho) {
        return new DespachoResponseDTO(despacho.getId(), despacho.getVenta().getId(),
                despacho.getTransporte() == null ? null : despacho.getTransporte().getId(),
                despacho.getTransporte() == null ? null : despacho.getTransporte().getPlaca(),
                despacho.getRegistradoPor().getId(), despacho.getRegistradoPor().getCorreo(), despacho.getEstado(),
                despacho.getFechaCreacion(), despacho.getFechaSalida(),
                despacho.getDetalles().stream().map(DetalleDespachoResponseDTO::fromEntity).toList());
    }
}
