package com.modepsa.modepsa_api.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.modepsa.modepsa_api.models.Despacho;

import jakarta.persistence.LockModeType;

public interface DespachoRepository extends JpaRepository<Despacho, Long> {
    @EntityGraph(attributePaths = { "venta", "transporte", "registradoPor", "detalles", "detalles.detalleVenta",
            "detalles.detalleVenta.articulo" })
    List<Despacho> findAllByOrderByFechaCreacionDesc();

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select d from Despacho d where d.id = :id")
    Optional<Despacho> bloquearPorId(@Param("id") Long id);
}