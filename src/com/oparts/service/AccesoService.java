package com.oparts.service;

import com.oparts.model.Rol;

// Decide si alguien puede entrar como administrador.
// Por ahora es una clave simple; cuando existan usuarios reales esto se reemplaza
// (con Spring Security) sin tocar el resto del programa.
public class AccesoService {
  private final String claveAdmin;

  public AccesoService(String claveAdmin) {
    this.claveAdmin = claveAdmin;
  }

  public Rol iniciarSesionAdmin(String clave) {
    if (clave == null || !claveAdmin.equals(clave)) {
      throw new PermisoDenegadoException("Clave incorrecta");
    }
    return Rol.ADMIN;
  }
}
