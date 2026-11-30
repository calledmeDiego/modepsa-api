package com.modepsa.modepsa_api.repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.modepsa.modepsa_api.models.Inventario;

import jakarta.persistence.LockModeType;

public interface InventarioRepository extends JpaRepository<Inventario, Long>{
    
    Optional<Inventario> findBySucursalIdAndArticuloId(Long sucursalId, Long articuloId);
    List<Inventario> findBySucursalIdOrderByArticuloNombre(Long sucursalId);
    List<Inventario> findByArticuloIdOrderBySucursalNombre(Long articuloId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select i from Inventario i where i.id = :id")
    Optional<Inventario> bloquearPorId(@Param("id") Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select i from Inventario i where i.sucursal.id = :sucursalId and i.articulo.id in :articuloIds order by i.articulo.id")
    List<Inventario> bloquearPorSucursalYArticulos(@Param("sucursalId") Long sucursalId,
            @Param("articuloIds") Collection<Long> articuloIds);
}
