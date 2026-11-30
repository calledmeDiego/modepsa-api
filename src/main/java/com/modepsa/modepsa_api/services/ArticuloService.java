package com.modepsa.modepsa_api.services;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.modepsa.modepsa_api.dto.articulo.ArticuloRequestDTO;
import com.modepsa.modepsa_api.dto.articulo.ArticuloResponseDTO;
import com.modepsa.modepsa_api.models.Articulo;
import com.modepsa.modepsa_api.models.Estado;
import com.modepsa.modepsa_api.models.enums.TipoArticulo;
import com.modepsa.modepsa_api.repository.ArticuloRepository;


@Service
@Transactional
public class ArticuloService {
    private final ArticuloRepository articuloRepository;

    public ArticuloService(ArticuloRepository articuloRepository) {
        this.articuloRepository = articuloRepository;
    }

    @Transactional(readOnly = true)
    public List<ArticuloResponseDTO> listar(TipoArticulo tipo) {
        return articuloRepository.findByTipoAndEstadoOrderByNombre(tipo, Estado.ACTIVO).stream()
                .map(ArticuloResponseDTO::fromEntity).toList();
    }

    @Transactional(readOnly = true)
    public ArticuloResponseDTO obtener(Long id, TipoArticulo tipo) {
        return ArticuloResponseDTO.fromEntity(buscarActivo(id, tipo));
    }

    public ArticuloResponseDTO crear(ArticuloRequestDTO request, TipoArticulo tipo) {
        String codigo = request.codigo().trim();
        if (articuloRepository.existsByCodigoIgnoreCase(codigo)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe un artículo con ese código.");
        }
        if (tipo == TipoArticulo.PRODUCTO_TERMINADO && request.precioUnitario() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El precio del producto terminado es obligatorio.");
        }
        Articulo articulo = new Articulo();
        copiar(request, tipo, articulo);
        articulo.setEstado(Estado.ACTIVO);
        return ArticuloResponseDTO.fromEntity(articuloRepository.save(articulo));
    }

    public ArticuloResponseDTO actualizar(Long id, ArticuloRequestDTO request, TipoArticulo tipo) {
        Articulo articulo = buscarActivo(id, tipo);
        String codigo = request.codigo().trim();
        if (articuloRepository.existsByCodigoIgnoreCaseAndIdNot(codigo, id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe un artículo con ese código.");
        }
        if (tipo == TipoArticulo.PRODUCTO_TERMINADO && request.precioUnitario() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El precio del producto terminado es obligatorio.");
        }
        copiar(request, tipo, articulo);
        return ArticuloResponseDTO.fromEntity(articulo);
    }

    public void desactivar(Long id, TipoArticulo tipo) {
        buscarActivo(id, tipo).setEstado(Estado.INACTIVO);
    }

    @Transactional(readOnly = true)
    public Articulo buscarProductoActivo(Long id) {
        return buscarActivo(id, TipoArticulo.PRODUCTO_TERMINADO);
    }

    @Transactional(readOnly = true)
    public Articulo buscarActivo(Long id, TipoArticulo tipo) {
        Articulo articulo = articuloRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Artículo no encontrado."));
        if (articulo.getTipo() != tipo || articulo.getEstado() != Estado.ACTIVO) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Artículo no encontrado.");
        }
        return articulo;
    }

    private void copiar(ArticuloRequestDTO request, TipoArticulo tipo, Articulo articulo) {
        articulo.setCodigo(request.codigo().trim());
        articulo.setNombre(request.nombre().trim());
        articulo.setDescripcion(limpiar(request.descripcion()));
        articulo.setTipo(tipo);
        articulo.setUnidadMedida(request.unidadMedida().trim());
        articulo.setPrecioUnitario(tipo == TipoArticulo.PRODUCTO_TERMINADO ? request.precioUnitario() : null);
    }

    // La descripción es opcional: puede llegar vacía o nula y se guarda como null
    private String limpiar(String valor) {
        return valor == null || valor.isBlank() ? null : valor.trim();
    }
}
