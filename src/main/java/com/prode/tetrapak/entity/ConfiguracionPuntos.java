package com.prode.tetrapak.entity;

import jakarta.persistence.*;

/**
 * Tabla parametrizable de puntos.
 * Claves esperadas: EXACTO, GANADOR, PENALES, FALLO
 */
@Entity
@Table(name = "configuracion_puntos")
public class ConfiguracionPuntos {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false, length = 50)
    private String clave;

    @Column(nullable = false)
    private Integer valor;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getClave() { return clave; }
    public void setClave(String clave) { this.clave = clave; }

    public Integer getValor() { return valor; }
    public void setValor(Integer valor) { this.valor = valor; }
}
