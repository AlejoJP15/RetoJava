package com.banco.api.controller;

import com.banco.api.dto.ReporteResponse;
import com.banco.api.service.ReporteService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Ejemplo: GET /api/reportes?clienteId=2&fecha=2022-02-01,2022-02-28
 */
@RestController
@RequestMapping("/reportes")
public class ReporteController {

    private final ReporteService reporteService;

    public ReporteController(ReporteService reporteService) {
        this.reporteService = reporteService;
    }

    @GetMapping
    public List<ReporteResponse> estadoDeCuenta(@RequestParam Long clienteId,
                                                @RequestParam String fecha) {
        return reporteService.estadoDeCuenta(clienteId, fecha);
    }
}
