package com.banco.api.entity;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** Prueba unitaria de la entidad de dominio Cliente. */
class ClienteTest {

    @Test
    void clienteHeredaDatosDePersonaYEstaActivo() {
        Cliente cliente = new Cliente();
        cliente.setId(1L);
        cliente.setNombre("Jose Lema");
        cliente.setIdentificacion("1712345678");
        cliente.setDireccion("Otavalo sn y principal");
        cliente.setTelefono("098254785");
        cliente.setContrasena("1234");
        cliente.setEstado(true);

        assertInstanceOf(Persona.class, cliente);
        assertEquals(1L, cliente.getClienteId());
        assertEquals("Jose Lema", cliente.getNombre());
        assertTrue(cliente.estaActivo());
    }

    @Test
    void clienteInactivoNoEstaActivo() {
        Cliente cliente = new Cliente();
        cliente.setEstado(false);
        assertFalse(cliente.estaActivo());
    }
}
