package com.betancourt.backend.domain.enums;

/**
 * Roles de los colaboradores del taller.
 * Se guardan como TEXTO en la base de datos (EnumType.STRING), por eso se pueden agregar valores nuevos sin migrar nada.
 */
public enum UserRole {
    SUPER_ADMIN,     // Control total: usuarios, roles y todos los módulos
    ADMIN,           // Jefe del taller: pedidos, proveedores, clientes, inventario y servicios
    ADMINISTRATIVO,  // Inventario
    AUXILIAR,        // Clientes y vehículos
    MECANICO,        // Servicios y asignaciones
    CLIENTE          // Reservado (los clientes del taller se gestionan en el módulo de Clientes, no como usuarios)
}
