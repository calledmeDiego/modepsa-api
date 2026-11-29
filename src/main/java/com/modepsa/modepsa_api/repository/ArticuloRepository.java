package com.modepsa.modepsa_api.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.modepsa.modepsa_api.models.Articulo;
import com.modepsa.modepsa_api.models.Estado;
import com.modepsa.modepsa_api.models.enums.TipoArticulo;

public interface ArticuloRepository extends JpaRepository<Articulo, Long> {
    List<Articulo> findByTipoAndEstadoOrderByNombre(TipoArticulo tipo, Estado estado);
    boolean existsByCodigoIgnoreCase(String codigo);
    boolean existsByCodigoIgnoreCaseAndIdNot(String codigo, Long id);
}
