package com.banco.api.controller;

import com.banco.api.dto.ClienteRequest;
import com.banco.api.dto.ClienteResponse;
import com.banco.api.exception.ResourceNotFoundException;
import com.banco.api.service.ClienteService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Pruebas unitarias del endpoint /clientes. */
@WebMvcTest(ClienteController.class)
class ClienteControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ClienteService clienteService;

    @Test
    void crearClienteDevuelve201() throws Exception {
        ClienteRequest request = new ClienteRequest("Jose Lema", "Masculino", 30, "1712345678",
                "Otavalo sn y principal", "098254785", "1234", true);
        ClienteResponse response = new ClienteResponse(1L, "Jose Lema", "Masculino", 30, "1712345678",
                "Otavalo sn y principal", "098254785", true);

        when(clienteService.crear(any(ClienteRequest.class))).thenReturn(response);

        mockMvc.perform(post("/clientes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.clienteId").value(1))
                .andExpect(jsonPath("$.nombre").value("Jose Lema"));
    }

    @Test
    void crearClienteSinNombreDevuelve400() throws Exception {
        ClienteRequest request = new ClienteRequest("", null, 30, "1712345678",
                null, null, "1234", true);

        mockMvc.perform(post("/clientes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje").value("Datos de entrada invalidos"));
    }

    @Test
    void obtenerClienteInexistenteDevuelve404() throws Exception {
        when(clienteService.obtener(99L))
                .thenThrow(new ResourceNotFoundException("Cliente no encontrado con id 99"));

        mockMvc.perform(get("/clientes/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensaje").value("Cliente no encontrado con id 99"));
    }
}
