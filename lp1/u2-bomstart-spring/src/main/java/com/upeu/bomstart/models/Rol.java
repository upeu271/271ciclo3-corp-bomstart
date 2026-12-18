package com.upeu.bomstart.models;

/**
 * S13: roles básicos de BomStart.
 * ADMIN administra el catálogo, los usuarios y los reportes; VENDEDOR registra ventas.
 * Spring Security los guarda con el prefijo ROLE_ (ROLE_ADMIN, ROLE_VENDEDOR).
 */
public enum Rol {
    ADMIN,
    VENDEDOR
}
