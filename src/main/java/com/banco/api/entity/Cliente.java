package com.banco.api.entity;

import jakarta.persistence.*;

/**
 * Cliente hereda de Persona. Su clave primaria (cliente_id) es a la vez
 * clave foranea hacia persona.persona_id.
 */
@Entity
@Table(name = "cliente")
@PrimaryKeyJoinColumn(name = "cliente_id")
public class Cliente extends Persona {

    @Column(nullable = false, length = 100)
    private String contrasena;

    @Column(nullable = false)
    private Boolean estado = Boolean.TRUE;

    public Long getClienteId() { return getId(); }

    public String getContrasena() { return contrasena; }
    public void setContrasena(String contrasena) { this.contrasena = contrasena; }

    public Boolean getEstado() { return estado; }
    public void setEstado(Boolean estado) { this.estado = estado; }

    /** Regla de dominio simple: un cliente solo opera si esta activo. */
    public boolean estaActivo() {
        return Boolean.TRUE.equals(estado);
    }
}
