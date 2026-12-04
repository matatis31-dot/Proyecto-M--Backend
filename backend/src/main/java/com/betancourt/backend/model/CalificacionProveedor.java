package com.betancourt.backend.model;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "calificaciones_proveedores")
public class CalificacionProveedor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String proveedor;

    @Column(nullable = false)
    private LocalDate fecha;

    @Column(nullable = false)
    private Integer tiempo;

    @Column(nullable = false)
    private Integer calidad;

    @Column(nullable = false)
    private Integer cumplimiento;

    @Column(nullable = false)
    private Integer precio;

    @Column(nullable = false, precision = 3, scale = 2)
    private BigDecimal promedio;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getProveedor() { return proveedor; }
    public void setProveedor(String proveedor) { this.proveedor = proveedor; }

    public LocalDate getFecha() { return fecha; }
    public void setFecha(LocalDate fecha) { this.fecha = fecha; }

    public Integer getTiempo() { return tiempo; }
    public void setTiempo(Integer tiempo) { this.tiempo = tiempo; }

    public Integer getCalidad() { return calidad; }
    public void setCalidad(Integer calidad) { this.calidad = calidad; }

    public Integer getCumplimiento() { return cumplimiento; }
    public void setCumplimiento(Integer cumplimiento) { this.cumplimiento = cumplimiento; }

    public Integer getPrecio() { return precio; }
    public void setPrecio(Integer precio) { this.precio = precio; }

    public BigDecimal getPromedio() { return promedio; }
    public void setPromedio(BigDecimal promedio) { this.promedio = promedio; }
}
