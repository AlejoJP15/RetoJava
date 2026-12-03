package com.banco.api.service.impl;

import com.banco.api.dto.CuentaRequest;
import com.banco.api.dto.CuentaResponse;
import com.banco.api.entity.Cliente;
import com.banco.api.entity.Cuenta;
import com.banco.api.exception.BusinessException;
import com.banco.api.exception.ResourceNotFoundException;
import com.banco.api.exception.SaldoNoDisponibleException;
import com.banco.api.repository.ClienteRepository;
import com.banco.api.repository.CuentaRepository;
import com.banco.api.repository.MovimientoRepository;
import com.banco.api.service.CuentaService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@Transactional
public class CuentaServiceImpl implements CuentaService {

    private final CuentaRepository cuentaRepository;
    private final ClienteRepository clienteRepository;
    private final MovimientoRepository movimientoRepository;

    public CuentaServiceImpl(CuentaRepository cuentaRepository,
                             ClienteRepository clienteRepository,
                             MovimientoRepository movimientoRepository) {
        this.cuentaRepository = cuentaRepository;
        this.clienteRepository = clienteRepository;
        this.movimientoRepository = movimientoRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<CuentaResponse> listar() {
        return cuentaRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public CuentaResponse obtener(Long id) {
        return toResponse(buscar(id));
    }

    @Override
    public CuentaResponse crear(CuentaRequest r) {
        if (cuentaRepository.existsByNumeroCuenta(r.numeroCuenta())) {
            throw new BusinessException("Ya existe la cuenta " + r.numeroCuenta());
        }
        Cuenta cuenta = new Cuenta();
        cuenta.setNumeroCuenta(r.numeroCuenta());
        cuenta.setTipoCuenta(r.tipoCuenta());
        cuenta.setSaldoInicial(r.saldoInicial());
        cuenta.setSaldoDisponible(r.saldoInicial()); // al crear, el disponible = inicial
        cuenta.setEstado(r.estado());
        cuenta.setCliente(buscarCliente(r.clienteId()));
        return toResponse(cuentaRepository.save(cuenta));
    }

    @Override
    public CuentaResponse actualizar(Long id, CuentaRequest r) {
        Cuenta cuenta = buscar(id);
        validarNumeroUnico(cuenta, r.numeroCuenta());
        cuenta.setNumeroCuenta(r.numeroCuenta());
        cuenta.setTipoCuenta(r.tipoCuenta());
        cambiarSaldoInicial(cuenta, r.saldoInicial());
        cuenta.setEstado(r.estado());
        cuenta.setCliente(buscarCliente(r.clienteId()));
        return toResponse(cuentaRepository.save(cuenta));
    }

    @Override
    public CuentaResponse actualizarParcial(Long id, CuentaRequest r) {
        Cuenta cuenta = buscar(id);
        if (r.numeroCuenta() != null) {
            validarNumeroUnico(cuenta, r.numeroCuenta());
            cuenta.setNumeroCuenta(r.numeroCuenta());
        }
        if (r.tipoCuenta() != null) cuenta.setTipoCuenta(r.tipoCuenta());
        if (r.saldoInicial() != null) cambiarSaldoInicial(cuenta, r.saldoInicial());
        if (r.estado() != null) cuenta.setEstado(r.estado());
        if (r.clienteId() != null) cuenta.setCliente(buscarCliente(r.clienteId()));
        return toResponse(cuentaRepository.save(cuenta));
    }

    @Override
    public void eliminar(Long id) {
        Cuenta cuenta = buscar(id);
        if (movimientoRepository.existsByCuentaId(id)) {
            throw new BusinessException(
                    "No se puede eliminar una cuenta con movimientos; puede desactivarla (estado=false)");
        }
        cuentaRepository.delete(cuenta);
    }

    // ---------- helpers ----------

    /** Si cambia el saldo inicial, el disponible se ajusta con la misma diferencia. */
    private void cambiarSaldoInicial(Cuenta cuenta, BigDecimal nuevoInicial) {
        BigDecimal diferencia = nuevoInicial.subtract(cuenta.getSaldoInicial());
        BigDecimal nuevoDisponible = cuenta.getSaldoDisponible().add(diferencia);
        if (nuevoDisponible.compareTo(BigDecimal.ZERO) < 0) {
            throw new SaldoNoDisponibleException();
        }
        cuenta.setSaldoInicial(nuevoInicial);
        cuenta.setSaldoDisponible(nuevoDisponible);
    }

    private void validarNumeroUnico(Cuenta actual, String numero) {
        if (!numero.equals(actual.getNumeroCuenta()) && cuentaRepository.existsByNumeroCuenta(numero)) {
            throw new BusinessException("Ya existe la cuenta " + numero);
        }
    }

    private Cuenta buscar(Long id) {
        return cuentaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cuenta no encontrada con id " + id));
    }

    private Cliente buscarCliente(Long clienteId) {
        return clienteRepository.findById(clienteId)
                .orElseThrow(() -> new ResourceNotFoundException("Cliente no encontrado con id " + clienteId));
    }

    private CuentaResponse toResponse(Cuenta c) {
        return new CuentaResponse(c.getId(), c.getNumeroCuenta(), c.getTipoCuenta(), c.getSaldoInicial(),
                c.getSaldoDisponible(), c.getEstado(), c.getCliente().getClienteId(), c.getCliente().getNombre());
    }
}
