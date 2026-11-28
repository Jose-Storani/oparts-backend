package com.oparts.service;

import com.oparts.model.ElementoCatalogo;
import com.oparts.repository.CatalogoRepository;

// Por ahora solo tiene una operación. Más adelante se suman listar, filtrar,
// buscar y las operaciones de admin (agregar, editar, borrar) con su control de permisos.
public class CatalogoService {
  private final CatalogoRepository repositorio;

  public CatalogoService(CatalogoRepository repositorio) {
    this.repositorio = repositorio;
  }

  public ElementoCatalogo obtenerItem(int id) {
    ElementoCatalogo item = repositorio.buscarPorId(id);
    if (item == null) {
      throw new IllegalArgumentException("No se encontró un item con el id " + id);
    }
    return item; 
  }
}
