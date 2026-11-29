package com.modepsa.modepsa_api.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.modepsa.modepsa_api.models.Sucursal;

public interface SucursalRepository extends JpaRepository<Sucursal, Long> {
    boolean existsByCodigoIgnoreCase(String codigo);
    boolean existsByCodigoIgnoreCaseAndIdNot(String codigo, Long id);
}