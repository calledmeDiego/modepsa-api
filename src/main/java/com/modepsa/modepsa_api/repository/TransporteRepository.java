package com.modepsa.modepsa_api.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.modepsa.modepsa_api.models.Estado;
import com.modepsa.modepsa_api.models.Transporte;

public interface TransporteRepository extends JpaRepository<Transporte, Long> {
    List<Transporte> findByEstadoOrderByPlaca(Estado estado);
    boolean existsByPlacaIgnoreCase(String placa);
    boolean existsByPlacaIgnoreCaseAndIdNot(String placa, Long id);
}
