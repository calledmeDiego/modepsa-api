package com.modepsa.modepsa_api.repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.modepsa.modepsa_api.models.enums.EstadoVenta;
import com.modepsa.modepsa_api.models.Venta;

import jakarta.persistence.LockModeType;

public interface VentaRepository extends JpaRepository<Venta, Long> {
    @EntityGraph(attributePaths = {"cliente", "vendedor", "sucursal", "detalles", "detalles.articulo"})
    List<Venta> findBySucursalIdOrderByFechaHoraDesc(Long sucursalId);

    @EntityGraph(attributePaths = {"cliente", "vendedor", "sucursal", "detalles", "detalles.articulo"})
    List<Venta> findByEstadoInOrderByFechaHoraAsc(Collection<EstadoVenta> estados);

    @EntityGraph(attributePaths = {"cliente", "vendedor", "sucursal", "detalles", "detalles.articulo"})
    Optional<Venta> findById(Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select v from Venta v where v.id = :id")
    Optional<Venta> bloquearPorId(@Param("id") Long id);
}
