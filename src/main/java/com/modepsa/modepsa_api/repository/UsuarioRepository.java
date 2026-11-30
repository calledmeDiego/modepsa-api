package com.modepsa.modepsa_api.repository;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import com.modepsa.modepsa_api.models.Rol;
import com.modepsa.modepsa_api.models.Usuario;
import java.util.Optional;

public interface UsuarioRepository extends  JpaRepository<Usuario, Long>{

    boolean existsByCorreoIgnoreCase(String correo);
    boolean existsByDniIgnoreCase(String dni);
    boolean existsByCelularIgnoreCase(String celular);
    boolean existsByCorreoIgnoreCaseAndIdNot(String correo, Long id);
    boolean existsByDniIgnoreCaseAndIdNot(String dni, Long id);
    boolean existsByCelularIgnoreCaseAndIdNot(String celular, Long id);
    boolean existsByRol(Rol rol);
    @EntityGraph(attributePaths = "sucursal")
    Optional<Usuario> findByCorreoIgnoreCase(String correo);
}
