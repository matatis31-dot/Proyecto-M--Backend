package com.betancourt.backend.model;

import jakarta.persistence.*;
import java.util.List;

@Entity
@Table(name = "pedidos")
public class Pedido {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idpedido;

    private String nombre;
    private String apellido;
    private String rol;
    private String proveedor;
    private String repuesto;
    private Integer cantidad;
    private String importancia;
    private String metodopago;
    private String estado;

    @ManyToMany
    @JoinTable(
        name = "pedidos_has_productos",
        joinColumns = @JoinColumn(name = "idpedido"),
        inverseJoinColumns = @JoinColumn(name = "idproducto")
    )
    private List<Producto> productos;

    public Pedido() {}

    public Pedido(Integer idpedido, String nombre, String apellido, String rol, String proveedor, String repuesto,
                  Integer cantidad, String importancia, String metodopago, List<Producto> productos) {
        this.idpedido = idpedido;
        this.nombre = nombre;
        this.apellido = apellido;
        this.rol = rol;
        this.proveedor = proveedor;
        this.repuesto = repuesto;
        this.cantidad = cantidad;
        this.importancia = importancia;
        this.metodopago = metodopago;
        this.productos = productos;
    }

    public Integer getIdpedido() { return idpedido; }
    public void setIdpedido(Integer idpedido) { this.idpedido = idpedido; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getApellido() { return apellido; }
    public void setApellido(String apellido) { this.apellido = apellido; }

    public String getRol() { return rol; }
    public void setRol(String rol) { this.rol = rol; }

    public String getProveedor() { return proveedor; }
    public void setProveedor(String proveedor) { this.proveedor = proveedor; }

    public String getRepuesto() { return repuesto; }
    public void setRepuesto(String repuesto) { this.repuesto = repuesto; }

    public Integer getCantidad() { return cantidad; }
    public void setCantidad(Integer cantidad) { this.cantidad = cantidad; }

    public String getImportancia() { return importancia; }
    public void setImportancia(String importancia) { this.importancia = importancia; }

    public String getMetodopago() { return metodopago; }
    public void setMetodopago(String metodopago) { this.metodopago = metodopago; }

    public List<Producto> getProductos() { return productos; }
    public void setProductos(List<Producto> productos) { this.productos = productos; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
}