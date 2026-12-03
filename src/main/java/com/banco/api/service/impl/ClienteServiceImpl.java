package com.banco.api.service.impl;

import com.banco.api.dto.ClienteRequest;
import com.banco.api.dto.ClienteResponse;
import com.banco.api.entity.Cliente;
import com.banco.api.exception.BusinessException;
import com.banco.api.exception.ResourceNotFoundException;
import com.banco.api.repository.ClienteRepository;
import com.banco.api.repository.CuentaRepository;
import com.banco.api.service.ClienteService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ClienteServiceImpl implements ClienteService {

    private final ClienteRepository clienteRepository;
    private final CuentaRepository cuentaRepository;

    public ClienteServiceImpl(ClienteRepository clienteRepository, CuentaRepository cuentaRepository) {
        this.clienteRepository = clienteRepository;
        this.cuentaRepository = cuentaRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ClienteResponse> listar() {
        return clienteRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ClienteResponse obtener(Long id) {
        return toResponse(buscar(id));
    }

    @Override
    public ClienteResponse crear(ClienteRequest request) {
        if (clienteRepository.existsByIdentificacion(request.identificacion())) {
            throw new BusinessException("Ya existe un cliente con la identificacion " + request.identificacion());
        }
        Cliente cliente = new Cliente();
        copiar(request, cliente);
        return toResponse(clienteRepository.save(cliente));
    }

    @Override
    public ClienteResponse actualizar(Long id, ClienteRequest request) {
        Cliente cliente = buscar(id);
        validarIdentificacionUnica(cliente, request.identificacion());
        copiar(request, cliente);
        return toResponse(clienteRepository.save(cliente));
    }

    @Override
    public ClienteResponse actualizarParcial(Long id, ClienteRequest r) {
        Cliente c = buscar(id);
        if (r.nombre() != null) c.setNombre(r.nombre());
        if (r.genero() != null) c.setGenero(r.genero());
        if (r.edad() != null) c.setEdad(r.edad());
        if (r.identificacion() != null) {
            validarIdentificacionUnica(c, r.identificacion());
            c.setIdentificacion(r.identificacion());
        }
        if (r.direccion() != null) c.setDireccion(r.direccion());
        if (r.telefono() != null) c.setTelefono(r.telefono());
        if (r.contrasena() != null) c.setContrasena(r.contrasena());
        if (r.estado() != null) c.setEstado(r.estado());
        return toResponse(clienteRepository.save(c));
    }

    @Override
    public void eliminar(Long id) {
        Cliente cliente = buscar(id);
        if (!cuentaRepository.findByClienteId(id).isEmpty()) {
            throw new BusinessException("No se puede eliminar el cliente porque tiene cuentas asociadas");
        }
        clienteRepository.delete(cliente);
    }

    // ---------- helpers ----------

    private Cliente buscar(Long id) {
        return clienteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cliente no encontrado con id " + id));
    }

    private void validarIdentificacionUnica(Cliente actual, String identificacion) {
        if (!identificacion.equals(actual.getIdentificacion())
                && clienteRepository.existsByIdentificacion(identificacion)) {
            throw new BusinessException("Ya existe un cliente con la identificacion " + identificacion);
        }
    }

    private void copiar(ClienteRequest r, Cliente c) {
        c.setNombre(r.nombre());
        c.setGenero(r.genero());
        c.setEdad(r.edad());
        c.setIdentificacion(r.identificacion());
        c.setDireccion(r.direccion());
        c.setTelefono(r.telefono());
        c.setContrasena(r.contrasena());
        c.setEstado(r.estado());
    }

    private ClienteResponse toResponse(Cliente c) {
        return new ClienteResponse(c.getClienteId(), c.getNombre(), c.getGenero(), c.getEdad(),
                c.getIdentificacion(), c.getDireccion(), c.getTelefono(), c.getEstado());
    }
}
