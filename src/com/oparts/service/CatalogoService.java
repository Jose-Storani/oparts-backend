package com.oparts.service;

import com.oparts.model.Categoria;
import com.oparts.model.ElementoCatalogo;
import com.oparts.model.Rareza;
import com.oparts.model.Rol;
import com.oparts.repository.CatalogoRepository;
import java.util.List;
import java.util.Map;

// operaciones del catalogo. Consultar lo puede hacer cualquiera;
// agregar, editar y eliminar solo admin
public class CatalogoService {
  private final CatalogoRepository repositorio;

  public CatalogoService(CatalogoRepository repositorio) {
    this.repositorio = repositorio;
  }

  //consultas

  public int cantidad() {
    return repositorio.cantidad();
  }

  public List<ElementoCatalogo> listarTodos() {
    return repositorio.listarTodos();
  }

  public List<ElementoCatalogo> listarPorCategoria(Categoria categoria) {
    return repositorio.listarPorCategoria(categoria);
  }

  public List<ElementoCatalogo> listarPorRareza(Rareza rareza) {
    return repositorio.listarPorRareza(rareza);
  }

  public List<ElementoCatalogo> buscarPorNombre(String texto) {
    return repositorio.buscarPorNombre(texto);
  }

  public Map<Categoria, Integer> contarPorCategoria() {
    return repositorio.contarPorCategoria();
  }

  public ElementoCatalogo obtenerItem(int id) {
    ElementoCatalogo item = repositorio.buscarPorId(id); // el repositorio devuelve null si no existe
    if (item == null) {
      throw new IllegalArgumentException("No se encontro un item con el id " + id);
    }
    return item; 
  }

  // solo admin

  
  public String[] columnasDe(Categoria categoria) {
    return repositorio.columnas(categoria);
  }

  // Valores actuales de un item, para mostrarlos al editar
  public String[] valoresActuales(Rol rol, int id) {
    exigirAdmin(rol, "editar items");
    return repositorio.valoresDe(id);
  }

  public ElementoCatalogo agregar(Rol rol, Categoria categoria, String[] valores) {
    exigirAdmin(rol, "agregar items");
    return repositorio.agregar(categoria, valores);
  }

  public ElementoCatalogo editar(Rol rol, int id, String[] valores) {
    exigirAdmin(rol, "editar items");
    return repositorio.reemplazar(id, valores);
  }

  public void eliminar(Rol rol, int id) {
    exigirAdmin(rol, "eliminar items");
    repositorio.eliminar(id);
  }

  private void exigirAdmin(Rol rol, String accion) {
    if (rol != Rol.ADMIN) {
      throw new PermisoDenegadoException("Solo un administrador puede " + accion);
    }
  }
}
