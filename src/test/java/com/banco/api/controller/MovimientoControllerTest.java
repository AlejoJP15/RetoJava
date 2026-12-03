package com.banco.api.controller;

import com.banco.api.dto.MovimientoRequest;
import com.banco.api.dto.MovimientoResponse;
import com.banco.api.exception.SaldoNoDisponibleException;
import com.banco.api.service.MovimientoService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Pruebas unitarias del endpoint /movimientos (F2 y F3). */
@WebMvcTest(MovimientoController.class)
class MovimientoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private MovimientoService movimientoService;

    @Test
    void registrarDepositoDevuelve201ConSaldoActualizado() throws Exception {
        MovimientoRequest request = new MovimientoRequest("225487", "Deposito", new BigDecimal("600"), null);
        MovimientoResponse response = new MovimientoResponse(1L, LocalDateTime.now(), "Deposito",
                new BigDecimal("600"), new BigDecimal("700"), "225487");

        when(movimientoService.registrar(any(MovimientoRequest.class))).thenReturn(response);

        mockMvc.perform(post("/movimientos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.saldo").value(700));
    }

    @Test
    void retiroSinSaldoDevuelve400ConMensaje() throws Exception {
        MovimientoRequest request = new MovimientoRequest("495878", "Retiro", new BigDecimal("1000"), null);

        when(movimientoService.registrar(any(MovimientoRequest.class)))
                .thenThrow(new SaldoNoDisponibleException());

        mockMvc.perform(post("/movimientos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje").value("Saldo no disponible"));
    }
}
