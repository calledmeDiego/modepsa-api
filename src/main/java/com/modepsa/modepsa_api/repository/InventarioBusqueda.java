package com.modepsa.modepsa_api.repository;

import java.util.List;

import com.modepsa.modepsa_api.models.Inventario;
import com.modepsa.modepsa_api.models.enums.TipoArticulo;

public interface InventarioBusqueda {
    List<Inventario> buscarInventario(Long sucursalId, Long articuloId, TipoArticulo tipo, String q,
            boolean soloProductosActivos);
}
