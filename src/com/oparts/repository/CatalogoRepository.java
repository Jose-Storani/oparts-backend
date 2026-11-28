package com.oparts.repository;

import com.oparts.model.Categoria;
import com.oparts.model.ElementoCatalogo;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

// Guarda el catálogo en memoria y sabe BUSCARLO. No decide quién puede hacer qué
// (eso es del servicio) ni imprime nada (eso es de la UI).
public class CatalogoRepository {
  // Clave = id del item. LinkedHashMap recuerda el orden en que se agregaron,
  // así listarTodos() devuelve los items en el mismo orden que el archivo.
  private final Map<Integer, ElementoCatalogo> porId = new LinkedHashMap<>();

  public CatalogoRepository(List<ElementoCatalogo> elementos) {
    for (ElementoCatalogo e : elementos) {
      // putIfAbsent devuelve null si el id era nuevo, o el item que ya estaba
      ElementoCatalogo previo = porId.putIfAbsent(e.getId(), e);
      if (previo != null) {
        throw new IllegalArgumentException("El id " + e.getId() + " está repetido en el catálogo");
      }
    }
  }

  public int cantidad() {
    return porId.size();
  }

  public List<ElementoCatalogo> listarTodos() {
    return List.copyOf(porId.values()); // copia: quien la reciba no puede tocar el catálogo
  }

  public List<ElementoCatalogo> listarPorCategoria(Categoria categoria) {
    List<ElementoCatalogo> resultado = new ArrayList<>();
    for (ElementoCatalogo e : porId.values()) {
      if (e.getCategoria() == categoria) {
        resultado.add(e);
      }
    }
    return resultado;
  }

  // Busca por parte del nombre, sin importar mayúsculas ni tildes:
  // "pocion" encuentra "Poción de curación". Si no se escribe nada, devuelve lista vacía.
  public List<ElementoCatalogo> buscarPorNombre(String texto) {
    List<ElementoCatalogo> resultado = new ArrayList<>();
    if (texto == null || texto.isBlank()) {
      return resultado;
    }
    String buscado = normalizar(texto);
    for (ElementoCatalogo e : porId.values()) {
      if (normalizar(e.getNombre()).contains(buscado)) {
        resultado.add(e);
      }
    }
    return resultado;
  }

  // Devuelve null si no existe ningún item con ese id.
  public ElementoCatalogo buscarPorId(int id) {
    return porId.get(id);
  }

  public Map<Categoria, Integer> contarPorCategoria() {
    Map<Categoria, Integer> cuentas = new EnumMap<>(Categoria.class);
    for (Categoria c : Categoria.values()) {
      cuentas.put(c, 0); // todas arrancan en 0, así aparecen aunque no tengan items
    }
    for (ElementoCatalogo e : porId.values()) {
      cuentas.put(e.getCategoria(), cuentas.get(e.getCategoria()) + 1);
    }
    return cuentas;
  }

  // "Poción" -> "pocion". NFD separa la letra de su tilde y luego borramos las tildes.
  private static String normalizar(String texto) {
    String sinTildes = Normalizer.normalize(texto, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
    return sinTildes.toLowerCase().trim();
  }
}
