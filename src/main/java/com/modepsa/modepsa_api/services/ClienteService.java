package com.modepsa.modepsa_api.services;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.modepsa.modepsa_api.dto.cliente.ClienteRequestDTO;
import com.modepsa.modepsa_api.dto.cliente.ClienteResponseDTO;
import com.modepsa.modepsa_api.models.Cliente;
import com.modepsa.modepsa_api.models.Estado;
import com.modepsa.modepsa_api.repository.ClienteRepository;

import org.springframework.transaction.annotation.Transactional;

@Service 
@Transactional 
public class ClienteService {
    private final ClienteRepository clienteRepositorio;

    public ClienteService(ClienteRepository clienteRepositorio) {
        this.clienteRepositorio = clienteRepositorio;
    }

    @Transactional(readOnly = true)
    public List<ClienteResponseDTO> listarClientes() {
        return clienteRepositorio.findByEstado(Estado.ACTIVO)
                .stream()
                .map(ClienteResponseDTO::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public ClienteResponseDTO buscarPorId(Long id) {
        Cliente cliente = findClienteOrThrow(id);
        return ClienteResponseDTO.fromEntity(cliente);
    }

    public ClienteResponseDTO registrarCliente(ClienteRequestDTO dto) {
        if (clienteRepositorio.existsByTipoDocumentoAndNumeroDocumento(dto.tipoDocumento(), dto.numeroDocumento().trim())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe un cliente con ese número de documento.");
        }

        Cliente cliente = new Cliente();
        copiarDatos(dto, cliente);
        cliente.setEstado(Estado.ACTIVO);

        Cliente guardado = clienteRepositorio.save(cliente);
        return ClienteResponseDTO.fromEntity(guardado);
    }


    public ClienteResponseDTO actualizarCliente(Long id, ClienteRequestDTO dto) {
        Cliente cliente = findClienteOrThrow(id);
        String numeroDocumento = dto.numeroDocumento().trim();
        if (clienteRepositorio.existsByTipoDocumentoAndNumeroDocumentoAndIdNot(
                dto.tipoDocumento(), numeroDocumento, id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe un cliente con ese número de documento.");
        }
        copiarDatos(dto, cliente);
        return ClienteResponseDTO.fromEntity(cliente);
    }

    public void desactivarCliente(Long id) {
        findClienteOrThrow(id).setEstado(Estado.INACTIVO);
    }



    private Cliente findClienteOrThrow(Long id) {
        return clienteRepositorio.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cliente no encontrado con ID: " + id));
    }

    private void copiarDatos(ClienteRequestDTO datos, Cliente user) {
        user.setNombres(limpiar(datos.nombres()));
        user.setApellidos(limpiar(datos.apellidos()));
        user.setCelular(limpiar(datos.celular()));
        user.setCorreo(limpiar(datos.correo()));
        user.setDireccion(limpiar(datos.direccion()));
        user.setNumeroDocumento(datos.numeroDocumento().trim());
        user.setRazonSocial(limpiar(datos.razonSocial()));
        user.setTipoDocumento(datos.tipoDocumento());
        user.setEstado(datos.estado() != null ? datos.estado() : Estado.ACTIVO);
    }

    // Los campos opcionales pueden llegar vacíos o nulos: se guardan como null
    private String limpiar(String valor) {
        return valor == null || valor.isBlank() ? null : valor.trim();
    }
}
