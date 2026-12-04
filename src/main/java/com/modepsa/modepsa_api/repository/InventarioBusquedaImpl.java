package com.modepsa.modepsa_api.repository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.modepsa.modepsa_api.models.Estado;
import com.modepsa.modepsa_api.models.Inventario;
import com.modepsa.modepsa_api.models.enums.TipoArticulo;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;

public class InventarioBusquedaImpl implements InventarioBusqueda {
    @PersistenceContext
    private EntityManager em;

    @Override
    public List<Inventario> buscarInventario(Long sucursalId, Long articuloId, TipoArticulo tipo, String q,
            boolean soloProductosActivos) {
        StringBuilder jpql = new StringBuilder(
                "SELECT i FROM Inventario i JOIN FETCH i.articulo a JOIN FETCH i.sucursal s WHERE 1 = 1");
        Map<String, Object> parametros = new HashMap<>();

        if (sucursalId != null) {
            jpql.append(" AND s.id = :sucursalId");
            parametros.put("sucursalId", sucursalId);
        }
        if (articuloId != null) {
            jpql.append(" AND a.id = :articuloId");
            parametros.put("articuloId", articuloId);
        }
        if (tipo != null) {
            jpql.append(" AND a.tipo = :tipo");
            parametros.put("tipo", tipo);
        }
        if (q != null && !q.isBlank()) {
            jpql.append(" AND (LOWER(a.nombre) LIKE :q OR LOWER(a.codigo) LIKE :q)");
            parametros.put("q", "%" + q.trim().toLowerCase() + "%");
        }
        // El vendedor solo ve productos terminados activos de sucursales activas
        if (soloProductosActivos) {
            jpql.append(" AND a.tipo = :productoTerminado AND a.estado = :activo AND s.estado = :activo");
            parametros.put("productoTerminado", TipoArticulo.PRODUCTO_TERMINADO);
            parametros.put("activo", Estado.ACTIVO);
        }
        jpql.append(" ORDER BY s.nombre, a.nombre");

        TypedQuery<Inventario> consulta = em.createQuery(jpql.toString(), Inventario.class);
        parametros.forEach(consulta::setParameter);
        return consulta.getResultList();
    }
}
