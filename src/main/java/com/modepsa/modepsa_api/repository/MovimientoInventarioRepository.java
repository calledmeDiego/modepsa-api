package com.modepsa.modepsa_api.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.modepsa.modepsa_api.models.MovimientoInventario;

public interface MovimientoInventarioRepository extends JpaRepository<MovimientoInventario, Long> {
    List<MovimientoInventario> findByInventarioIdOrderByFechaHoraDesc(Long inventarioId);
}
