package com.betancourt.backend.model;

import jakarta.persistence.*;

@Entity
@Table(name = "proveedores")
public class Proveedor {

    public static final String ESTADO_ACTIVO = "Activo";
    public static final String ESTADO_PENDIENTE = "Pendiente";
    public static final String ESTADO_INACTIVO = "Inactivo";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false, length = 20)
    private String nit;

    @Column(nullable = false, length = 100)
    private String nombre;

    @Column(length = 30)
    private String telefono;

    @Column(length = 150)
    private String correo;

    @Column(length = 200)
    private String direccion;

    // Columna nueva (nullable para que ddl-auto=update pueda agregarla sin tocar los datos existentes)
    @Column(length = 100)
    private String ciudad;

    // Columna original (boolean). Se mantiene sincronizada con estadoProveedor: true = "Activo".
    @Column(nullable = false)
    private Boolean estado = true;

    // Columna nueva: Activo / Pendiente / Inactivo (el formulario de React maneja los tres estados)
    @Column(name = "estado_proveedor", length = 20)
    private String estadoProveedor = ESTADO_ACTIVO;

    public Proveedor() {}

    public Proveedor(Long id, String nit, String nombre, String telefono, String correo, String direccion, Boolean estado) {
        this.id = id;
        this.nit = nit;
        this.nombre = nombre;
        this.telefono = telefono;
        this.correo = correo;
        this.direccion = direccion;
        this.estado = estado;
        this.estadoProveedor = Boolean.TRUE.equals(estado) ? ESTADO_ACTIVO : ESTADO_INACTIVO;
    }

    // Getters y Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNit() { return nit; }
    public void setNit(String nit) { this.nit = nit; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }

    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }

    public String getDireccion() { return direccion; }
    public void setDireccion(String direccion) { this.direccion = direccion; }

    public String getCiudad() { return ciudad; }
    public void setCiudad(String ciudad) { this.ciudad = ciudad; }

    public Boolean getEstado() { return estado; }
    public void setEstado(Boolean estado) { this.estado = estado; }

    /** Si la fila es antigua (estado_proveedor null) se deduce del boolean original. */
    public String getEstadoProveedor() {
        if (estadoProveedor != null) return estadoProveedor;
        return Boolean.TRUE.equals(estado) ? ESTADO_ACTIVO : ESTADO_INACTIVO;
    }

    /** Cambia el estado y mantiene sincronizado el boolean original (solo "Activo" cuenta como true). */
    public void setEstadoProveedor(String estadoProveedor) {
        this.estadoProveedor = estadoProveedor;
        this.estado = ESTADO_ACTIVO.equals(estadoProveedor);
    }
}
