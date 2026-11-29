package com.betancourt.backend.model;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "pro_calificaciones")
public class ProCalificacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String proveedor;
    private LocalDate fecha;
    private Integer tiempo;
    private Integer calidad;
    private Integer cumplimiento;
    private Integer precio;
    private Double promedio;

    public ProCalificacion() {}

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

    public Double getPromedio() { return promedio; }
    public void setPromedio(Double promedio) { this.promedio = promedio; }
}