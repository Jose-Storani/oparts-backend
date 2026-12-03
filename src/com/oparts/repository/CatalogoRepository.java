package com.oparts.repository;

import com.oparts.model.Categoria;
import com.oparts.model.ElementoCatalogo;
import com.oparts.model.ItemConRareza;
import com.oparts.model.Rareza;
import java.io.IOException;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

// Guarda el catalogo en memoria
public class CatalogoRepository {
  // Clave = id del item, linkedHashMap para que listarTodos devuelva los items en el mismo orden que el archivo.
  private final Map<Integer, ElementoCatalogo> catalogoEnMemoria = new LinkedHashMap<>();

  private final ArchivoCatalogo archivo; 
  private final ConversorCatalogo conversor = new ConversorCatalogo();

  public CatalogoRepository(List<ElementoCatalogo> elementos, ArchivoCatalogo archivo) {
    this.archivo = archivo;
    for (ElementoCatalogo e : elementos) {
      // putIfAbsent devuelve null si el id era nuevo 
      ElementoCatalogo previo = catalogoEnMemoria.putIfAbsent(e.getId(), e);
      if (previo != null) {
        throw new IllegalArgumentException("El id " + e.getId() + " esta repetido en el catalogo");
      }
    }
  }

  public int cantidad() {
    return catalogoEnMemoria.size();
  }

  public List<ElementoCatalogo> listarTodos() {
    return new ArrayList<>(catalogoEnMemoria.values());
  }

  public List<ElementoCatalogo> listarPorCategoria(Categoria categoria) {
    List<ElementoCatalogo> resultado = new ArrayList<>();
    for (ElementoCatalogo e : catalogoEnMemoria.values()) {
      if (e.getCategoria() == categoria) {
        resultado.add(e);
      }
    }
    return resultado;
  }

  public List<ElementoCatalogo> listarPorRareza(Rareza rareza) {
    List<ElementoCatalogo> resultado = new ArrayList<>();
    for (ElementoCatalogo e : catalogoEnMemoria.values()) {
      if (e instanceof ItemConRareza conRareza && conRareza.getRareza() == rareza) {
        resultado.add(e);
      }
    }
    return resultado;
  }

  // Busca por parte del nombre sin importar mayus ni tildes:
  public List<ElementoCatalogo> buscarPorNombre(String texto) {
    List<ElementoCatalogo> resultado = new ArrayList<>();
    if (texto == null || texto.isBlank()) {
      return resultado;
    }
    String buscado = normalizar(texto);
    for (ElementoCatalogo e : catalogoEnMemoria.values()) {
      if (normalizar(e.getNombre()).contains(buscado)) {
        resultado.add(e);
      }
    }
    return resultado;
  }

  // Devuelve null si no existe ningun item con ese id.
  public ElementoCatalogo buscarPorId(int id) {
    return catalogoEnMemoria.get(id); 
  }

  public Map<Categoria, Integer> contarPorCategoria() {
    Map<Categoria, Integer> cuentas = new EnumMap<>(Categoria.class);
    for (Categoria c : Categoria.values()) {
      cuentas.put(c, 0); // todas arrancan en 0, asi aparecen aunque no tengan items
    }
    for (ElementoCatalogo e : catalogoEnMemoria.values()) {
      cuentas.put(e.getCategoria(), cuentas.get(e.getCategoria()) + 1);
    }
    return cuentas;
  }


  //ESTO CORRESPONDE AL ADMIN

  // prximo id libre: el mayor que existe + 1
  public int proximoId() {
    int mayor = 0;
    for (int id : catalogoEnMemoria.keySet()) {
      if (id > mayor) {
        mayor = id;
      }
    }
    return mayor + 1;
  }

  public String[] columnas(Categoria categoria) {
    return EsquemaCatalogo.columnas(categoria);
  }

  public String[] valoresDe(int id) {
    return EsquemaCatalogo.valoresDe(existeEnMemoria(id));
  }

  public ElementoCatalogo agregar(Categoria categoria, String[] valores) {
    
    int id = proximoId();
    String linea = EsquemaCatalogo.armarLinea(categoria, id, valores);
    ElementoCatalogo nuevo = convertir(linea); // si algun dato es invalido, lanza el error
    try {
      archivo.agregar(linea);
    } catch (IOException e) {
      throw new ErrorDeGuardado("No se pudo guardar en el archivo: " + e.getMessage(), e);
    }
    catalogoEnMemoria.put(id, nuevo);
    return nuevo;
  }

  // reemplaza los datos de un item. La categoria y el id no cambian.
  public ElementoCatalogo reemplazar(int id, String[] valores) {
    
    Categoria categoria = existeEnMemoria(id).getCategoria();
    String linea = EsquemaCatalogo.armarLinea(categoria, id, valores);
    ElementoCatalogo nuevo = convertir(linea);
    try {
      archivo.reemplazar(id, linea);
    } catch (IOException e) {
      throw new ErrorDeGuardado("No se pudo guardar en el archivo: " + e.getMessage(), e);
    }
    catalogoEnMemoria.put(id, nuevo); // misma clave: conserva su posicin en el listado
    return nuevo;
  }

  public void eliminar(int id) {
    
    existeEnMemoria(id);
    try {
      archivo.eliminar(id);
    } catch (IOException e) {
      throw new ErrorDeGuardado("No se pudo guardar en el archivo: " + e.getMessage(), e);
    }
    catalogoEnMemoria.remove(id);
  }

  private ElementoCatalogo existeEnMemoria(int id) {
    ElementoCatalogo item = catalogoEnMemoria.get(id);
    if (item == null) {
      throw new IllegalArgumentException("No se encontro un item con el id " + id);
    }
    return item;
  }


  
  private ElementoCatalogo convertir(String linea) {
    return conversor.convertir(new LineaCatalogo(0, linea, linea.split(";", -1)));
  }

  
  private static String normalizar(String texto) {
    String sinTildes = Normalizer.normalize(texto, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
    return sinTildes.toLowerCase().trim();
  }
}
