package com.banco.api.service;

import com.banco.api.dto.ReporteResponse;

import java.util.List;

public interface ReporteService {

    /**
     * @param clienteId id del cliente
     * @param rangoFechas formato "yyyy-MM-dd,yyyy-MM-dd"
     */
    List<ReporteResponse> estadoDeCuenta(Long clienteId, String rangoFechas);
}
