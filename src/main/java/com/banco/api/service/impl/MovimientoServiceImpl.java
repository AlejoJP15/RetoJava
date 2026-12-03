package com.banco.api.service.impl;

import com.banco.api.dto.MovimientoRequest;
import com.banco.api.dto.MovimientoResponse;
import com.banco.api.entity.Cuenta;
import com.banco.api.entity.Movimiento;
import com.banco.api.exception.BusinessException;
import com.banco.api.exception.ResourceNotFoundException;
import com.banco.api.exception.SaldoNoDisponibleException;
import com.banco.api.repository.CuentaRepository;
import com.banco.api.repository.MovimientoRepository;
import com.banco.api.service.MovimientoService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.text.Normalizer;
import java.time.LocalDateTime;
import java.util.List;

/**
 * F2: registrar movimientos (positivos o negativos), actualizar el saldo disponible
 *     y guardar el historial de transacciones.
 * F3: si el saldo no alcanza se lanza "Saldo no disponible".
 */
@Service
@Transactional
public class MovimientoServiceImpl implements MovimientoService {

    public static final String DEPOSITO = "Deposito";
    public static final String RETIRO = "Retiro";

    private final MovimientoRepository movimientoRepository;
    private final CuentaRepository cuentaRepository;

    public MovimientoServiceImpl(MovimientoRepository movimientoRepository, CuentaRepository cuentaRepository) {
        this.movimientoRepository = movimientoRepository;
        this.cuentaRepository = cuentaRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<MovimientoResponse> listar() {
        return movimientoRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public MovimientoResponse obtener(Long id) {
        return toResponse(buscar(id));
    }

    @Override
    public MovimientoResponse registrar(MovimientoRequest r) {
        Cuenta cuenta = cuentaRepository.findByNumeroCuenta(r.numeroCuenta())
                .orElseThrow(() -> new ResourceNotFoundException("Cuenta no encontrada: " + r.numeroCuenta()));

        if (!Boolean.TRUE.equals(cuenta.getEstado())) {
            throw new BusinessException("La cuenta " + cuenta.getNumeroCuenta() + " esta inactiva");
        }

        String tipo = normalizarTipo(r.tipoMovimiento());
        BigDecimal valor = valorConSigno(tipo, r.valor());

        BigDecimal nuevoSaldo = cuenta.getSaldoDisponible().add(valor);
        if (nuevoSaldo.compareTo(BigDecimal.ZERO) < 0) {
            throw new SaldoNoDisponibleException(); // F3
        }

        cuenta.setSaldoDisponible(nuevoSaldo);
        cuentaRepository.save(cuenta);

        Movimiento m = new Movimiento();
        m.setCuenta(cuenta);
        m.setTipoMovimiento(tipo);
        m.setValor(valor);
        m.setSaldo(nuevoSaldo);
        m.setFecha(r.fecha() != null ? r.fecha() : LocalDateTime.now());
        return toResponse(movimientoRepository.save(m));
    }

    @Override
    public MovimientoResponse actualizar(Long id, MovimientoRequest r) {
        Movimiento m = buscar(id);
        Cuenta cuenta = m.getCuenta();

        if (!cuenta.getNumeroCuenta().equals(r.numeroCuenta())) {
            throw new BusinessException("No se puede cambiar la cuenta de un movimiento existente");
        }

        String tipo = normalizarTipo(r.tipoMovimiento());
        BigDecimal nuevoValor = valorConSigno(tipo, r.valor());

        // Se revierte el valor anterior y se aplica el nuevo
        BigDecimal diferencia = nuevoValor.subtract(m.getValor());
        BigDecimal nuevoSaldoCuenta = cuenta.getSaldoDisponible().add(diferencia);
        if (nuevoSaldoCuenta.compareTo(BigDecimal.ZERO) < 0) {
            throw new SaldoNoDisponibleException();
        }

        cuenta.setSaldoDisponible(nuevoSaldoCuenta);
        cuentaRepository.save(cuenta);

        m.setTipoMovimiento(tipo);
        m.setValor(nuevoValor);
        m.setSaldo(m.getSaldo().add(diferencia));
        if (r.fecha() != null) m.setFecha(r.fecha());
        return toResponse(movimientoRepository.save(m));
    }

    @Override
    public void eliminar(Long id) {
        Movimiento m = buscar(id);
        Cuenta cuenta = m.getCuenta();

        // Al eliminar se revierte el efecto del movimiento sobre el saldo
        BigDecimal nuevoSaldo = cuenta.getSaldoDisponible().subtract(m.getValor());
        if (nuevoSaldo.compareTo(BigDecimal.ZERO) < 0) {
            throw new SaldoNoDisponibleException();
        }
        cuenta.setSaldoDisponible(nuevoSaldo);
        cuentaRepository.save(cuenta);
        movimientoRepository.delete(m);
    }

    // ---------- helpers ----------

    /** Acepta "deposito", "Depósito", "RETIRO", etc. */
    String normalizarTipo(String tipo) {
        String limpio = Normalizer.normalize(tipo.trim(), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase();
        return switch (limpio) {
            case "deposito" -> DEPOSITO;
            case "retiro" -> RETIRO;
            default -> throw new BusinessException("Tipo de movimiento invalido. Use 'Deposito' o 'Retiro'");
        };
    }

    /** Un retiro siempre resta y un deposito siempre suma, sin importar el signo enviado. */
    BigDecimal valorConSigno(String tipo, BigDecimal valor) {
        if (valor.compareTo(BigDecimal.ZERO) == 0) {
            throw new BusinessException("El valor del movimiento no puede ser 0");
        }
        return RETIRO.equals(tipo) ? valor.abs().negate() : valor.abs();
    }

    private Movimiento buscar(Long id) {
        return movimientoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Movimiento no encontrado con id " + id));
    }

    private MovimientoResponse toResponse(Movimiento m) {
        return new MovimientoResponse(m.getId(), m.getFecha(), m.getTipoMovimiento(), m.getValor(),
                m.getSaldo(), m.getCuenta().getNumeroCuenta());
    }
}
