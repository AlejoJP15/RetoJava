package com.banco.api.service;

import com.banco.api.dto.MovimientoRequest;
import com.banco.api.dto.MovimientoResponse;
import com.banco.api.entity.Cliente;
import com.banco.api.entity.Cuenta;
import com.banco.api.entity.Movimiento;
import com.banco.api.exception.SaldoNoDisponibleException;
import com.banco.api.repository.CuentaRepository;
import com.banco.api.repository.MovimientoRepository;
import com.banco.api.service.impl.MovimientoServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/** Prueba la logica de negocio de F2 y F3 sin base de datos (repositorios simulados). */
@ExtendWith(MockitoExtension.class)
class MovimientoServiceImplTest {

    @Mock
    private MovimientoRepository movimientoRepository;

    @Mock
    private CuentaRepository cuentaRepository;

    @InjectMocks
    private MovimientoServiceImpl service;

    private Cuenta cuenta;

    @BeforeEach
    void setUp() {
        Cliente cliente = new Cliente();
        cliente.setId(1L);
        cliente.setNombre("Jose Lema");

        cuenta = new Cuenta();
        cuenta.setId(1L);
        cuenta.setNumeroCuenta("478758");
        cuenta.setTipoCuenta("Ahorro");
        cuenta.setSaldoInicial(new BigDecimal("2000"));
        cuenta.setSaldoDisponible(new BigDecimal("2000"));
        cuenta.setEstado(true);
        cuenta.setCliente(cliente);
    }

    @Test
    void retiroActualizaSaldoDisponible() {
        when(cuentaRepository.findByNumeroCuenta("478758")).thenReturn(Optional.of(cuenta));
        when(movimientoRepository.save(any(Movimiento.class))).thenAnswer(inv -> inv.getArgument(0));

        // valor positivo con tipo Retiro: debe guardarse como -575
        MovimientoResponse r = service.registrar(
                new MovimientoRequest("478758", "Retiro", new BigDecimal("575"), null));

        assertEquals(0, new BigDecimal("-575").compareTo(r.valor()));
        assertEquals(0, new BigDecimal("1425").compareTo(r.saldo()));
        assertEquals(0, new BigDecimal("1425").compareTo(cuenta.getSaldoDisponible()));
    }

    @Test
    void retiroMayorAlSaldoLanzaSaldoNoDisponible() {
        when(cuentaRepository.findByNumeroCuenta("478758")).thenReturn(Optional.of(cuenta));

        SaldoNoDisponibleException ex = assertThrows(SaldoNoDisponibleException.class, () ->
                service.registrar(new MovimientoRequest("478758", "Retiro", new BigDecimal("5000"), null)));

        assertEquals("Saldo no disponible", ex.getMessage());
        verify(movimientoRepository, never()).save(any());
    }
}
