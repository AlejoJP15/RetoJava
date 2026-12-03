package com.banco.api.service.impl;

import com.banco.api.dto.ReporteResponse;
import com.banco.api.entity.Cuenta;
import com.banco.api.exception.BusinessException;
import com.banco.api.exception.ResourceNotFoundException;
import com.banco.api.repository.ClienteRepository;
import com.banco.api.repository.MovimientoRepository;
import com.banco.api.service.ReporteService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

/** F4 (opcional para Junior): reporte "Estado de cuenta" por cliente y rango de fechas. */
@Service
@Transactional(readOnly = true)
public class ReporteServiceImpl implements ReporteService {

    private final ClienteRepository clienteRepository;
    private final MovimientoRepository movimientoRepository;

    public ReporteServiceImpl(ClienteRepository clienteRepository, MovimientoRepository movimientoRepository) {
        this.clienteRepository = clienteRepository;
        this.movimientoRepository = movimientoRepository;
    }

    @Override
    public List<ReporteResponse> estadoDeCuenta(Long clienteId, String rangoFechas) {
        if (!clienteRepository.existsById(clienteId)) {
            throw new ResourceNotFoundException("Cliente no encontrado con id " + clienteId);
        }

        LocalDate[] rango = parsearRango(rangoFechas);

        return movimientoRepository
                .findByCuentaClienteIdAndFechaBetweenOrderByFechaAsc(
                        clienteId, rango[0].atStartOfDay(), rango[1].plusDays(1).atStartOfDay().minusNanos(1))
                .stream()
                .map(m -> {
                    Cuenta c = m.getCuenta();
                    return new ReporteResponse(
                            m.getFecha().toLocalDate(),
                            c.getCliente().getNombre(),
                            c.getNumeroCuenta(),
                            c.getTipoCuenta(),
                            c.getSaldoInicial(),
                            c.getEstado(),
                            m.getValor(),
                            m.getSaldo());
                })
                .toList();
    }

    /** Recibe "2022-02-01,2022-02-28" y devuelve [desde, hasta]. */
    private LocalDate[] parsearRango(String rango) {
        String[] partes = rango.split(",");
        if (partes.length != 2) {
            throw new BusinessException("El parametro fecha debe tener el formato yyyy-MM-dd,yyyy-MM-dd");
        }
        try {
            LocalDate desde = LocalDate.parse(partes[0].trim());
            LocalDate hasta = LocalDate.parse(partes[1].trim());
            if (desde.isAfter(hasta)) {
                throw new BusinessException("La fecha inicial no puede ser mayor que la final");
            }
            return new LocalDate[]{desde, hasta};
        } catch (DateTimeParseException e) {
            throw new BusinessException("El parametro fecha debe tener el formato yyyy-MM-dd,yyyy-MM-dd");
        }
    }
}
