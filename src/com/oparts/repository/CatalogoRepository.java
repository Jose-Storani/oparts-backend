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

// Guarda el catálogo en memoria y sabe BUSCARLO. No decide quién puede hacer qué
// (eso es del servicio) ni imprime nada (eso es de la UI).
public class CatalogoRepository {
  // Clave = id del item. LinkedHashMap recuerda el orden en que se agregaron,
  // así listarTodos() devuelve los items en el mismo orden que el archivo.
  private final Map<Integer, ElementoCatalogo> porId = new LinkedHashMap<>();

  private final ArchivoCatalogo archivo; // null = solo lectura (no se puede modificar)
  private final ConversorCatalogo conversor = new ConversorCatalogo();

  public CatalogoRepository(List<ElementoCatalogo> elementos) {
    this(elementos, null);
  }

  public CatalogoRepository(List<ElementoCatalogo> elementos, ArchivoCatalogo archivo) {
    this.archivo = archivo;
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

  // Solo algunas categorías tienen rareza (CyberPunk, SteamPunk, O-Part), por eso
  // preguntamos "¿este item es de los que tienen rareza?" antes de leerla.
  public List<ElementoCatalogo> listarPorRareza(Rareza rareza) {
    List<ElementoCatalogo> resultado = new ArrayList<>();
    for (ElementoCatalogo e : porId.values()) {
      if (e instanceof ItemConRareza conRareza && conRareza.getRareza() == rareza) {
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
  // El repositorio solo informa; decidir qué hacer con ese null es trabajo del servicio.
  public ElementoCatalogo buscarPorId(int id) {
    return porId.get(id); // Map.get devuelve null cuando la clave no está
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

  // ---------- Modificaciones (cada una escribe en el archivo ANTES de tocar la memoria) ----------

  // El próximo id libre: el mayor que existe más 1
  public int proximoId() {
    int mayor = 0;
    for (int id : porId.keySet()) {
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
    return EsquemaCatalogo.valoresDe(existente(id));
  }

  public ElementoCatalogo agregar(Categoria categoria, String[] valores) {
    exigirModificable();
    int id = proximoId();
    String linea = EsquemaCatalogo.armarLinea(categoria, id, valores);
    ElementoCatalogo nuevo = convertir(linea); // si algún dato es inválido, lanza el error acá
    try {
      archivo.agregar(linea);
    } catch (IOException e) {
      throw new ErrorDeGuardado("No se pudo guardar en el archivo: " + e.getMessage(), e);
    }
    porId.put(id, nuevo);
    return nuevo;
  }

  // Reemplaza los datos de un item. La categoría y el id no cambian.
  public ElementoCatalogo reemplazar(int id, String[] valores) {
    exigirModificable();
    Categoria categoria = existente(id).getCategoria();
    String linea = EsquemaCatalogo.armarLinea(categoria, id, valores);
    ElementoCatalogo nuevo = convertir(linea);
    try {
      archivo.reemplazar(id, linea);
    } catch (IOException e) {
      throw new ErrorDeGuardado("No se pudo guardar en el archivo: " + e.getMessage(), e);
    }
    porId.put(id, nuevo); // misma clave: conserva su posición en el listado
    return nuevo;
  }

  public void eliminar(int id) {
    exigirModificable();
    existente(id);
    try {
      archivo.eliminar(id);
    } catch (IOException e) {
      throw new ErrorDeGuardado("No se pudo guardar en el archivo: " + e.getMessage(), e);
    }
    porId.remove(id);
  }

  private ElementoCatalogo existente(int id) {
    ElementoCatalogo item = porId.get(id);
    if (item == null) {
      throw new IllegalArgumentException("No se encontró un item con el id " + id);
    }
    return item;
  }

  private void exigirModificable() {
    if (archivo == null) {
      throw new ErrorDeGuardado("Este catálogo es de solo lectura");
    }
  }

  // Pasa por el mismo conversor que usa la carga del archivo, así valen las mismas reglas
  private ElementoCatalogo convertir(String linea) {
    return conversor.convertir(new LineaCatalogo(0, linea, linea.split(";", -1)));
  }

  // "Poción" -> "pocion". NFD separa la letra de su tilde y luego borramos las tildes.
  private static String normalizar(String texto) {
    String sinTildes = Normalizer.normalize(texto, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
    return sinTildes.toLowerCase().trim();
  }
}
