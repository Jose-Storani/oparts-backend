package com.oparts.repository;

import com.oparts.model.Arma;
import com.oparts.model.Categoria;
import com.oparts.model.ElementoCatalogo;
import com.oparts.model.ItemConDescripcion;
import com.oparts.model.ItemConEfecto;
import com.oparts.model.ItemConRareza;
import com.oparts.model.Kundum;
import com.oparts.model.KundumItem;
import com.oparts.model.OPart;
import com.oparts.model.Rareza;
import com.oparts.model.Vehiculo;

// Describe cómo se ve cada categoría en el archivo. Es lo contrario de ConversorCatalogo:
//   ConversorCatalogo: línea de texto  ->  objeto
//   EsquemaCatalogo:   objeto          ->  valores de texto  ->  línea
// Los valores van en el MISMO orden que las columnas del archivo (sin categoría ni id).
public class EsquemaCatalogo {

  // Nombres de las columnas de cada categoría (se usan para pedir los datos al admin)
  public static String[] columnas(Categoria categoria) {
    switch (categoria) {
      case CYBERPUNK:
      case STEAMPUNK:
        return new String[] {"nombre", "descripción", "efecto", "rareza", "precio"};
      case OPART:
        return new String[] {"nombre", "descripción", "efecto", "rareza", "precio",
            "afinidad", "costo MP", "rango"};
      case ARMA:
        return new String[] {"nombre", "tipo", "dificultad", "daño", "durabilidad",
            "penalización", "precio"};
      case MAGICO:
        return new String[] {"nombre", "descripción", "efecto", "precio"};
      case BASICO:
        return new String[] {"nombre", "descripción", "precio"};
      case VEHICULO:
        return new String[] {"nombre", "precio mínimo", "precio máximo"};
      case KUNDUM:
        return new String[] {"tipo", "precio"};
      case KUNDUM_ITEM:
        return new String[] {"nombre", "descripción", "efecto"};
      default:
        throw new IllegalArgumentException("Categoría sin esquema: " + categoria);
    }
  }

  // Valores actuales de un item, listos para mostrarlos o volver a escribirlos
  public static String[] valoresDe(ElementoCatalogo e) {
    // La categoría garantiza de qué clase es el objeto, por eso los casts son seguros
    switch (e.getCategoria()) {
      case CYBERPUNK:
      case STEAMPUNK: {
        ItemConRareza i = (ItemConRareza) e;
        return new String[] {i.getNombre(), texto(i.getDescripcion()), texto(i.getEfecto()),
            rareza(i.getRareza()), String.valueOf(i.getPrecioMin())};
      }
      case OPART: {
        OPart o = (OPart) e;
        return new String[] {o.getNombre(), texto(o.getDescripcion()), texto(o.getEfecto()),
            rareza(o.getRareza()), String.valueOf(o.getPrecioMin()),
            numero(o.getAfinidad()), numero(o.getCostoMP()), rareza(o.getRango())};
      }
      case ARMA: {
        Arma a = (Arma) e;
        return new String[] {a.getNombre(), a.getTipo().name(), String.valueOf(a.getDificultad()),
            a.getDano(), String.valueOf(a.getDurabilidad()), String.valueOf(a.getPenalizacion()),
            String.valueOf(a.getPrecioMin())};
      }
      case MAGICO: {
        ItemConEfecto m = (ItemConEfecto) e;
        return new String[] {m.getNombre(), texto(m.getDescripcion()), texto(m.getEfecto()),
            String.valueOf(m.getPrecioMin())};
      }
      case BASICO: {
        ItemConDescripcion b = (ItemConDescripcion) e;
        return new String[] {b.getNombre(), texto(b.getDescripcion()),
            String.valueOf(b.getPrecioMin())};
      }
      case VEHICULO: {
        Vehiculo v = (Vehiculo) e;
        return new String[] {v.getNombre(), String.valueOf(v.getPrecioMin()),
            String.valueOf(v.getPrecioMax())};
      }
      case KUNDUM: {
        Kundum k = (Kundum) e;
        return new String[] {k.getTipo().getEtiqueta(), String.valueOf(k.getPrecioMin())};
      }
      case KUNDUM_ITEM: {
        KundumItem k = (KundumItem) e;
        return new String[] {k.getNombre(), texto(k.getDescripcion()), texto(k.getEfecto())};
      }
      default:
        throw new IllegalArgumentException("Categoría sin esquema: " + e.getCategoria());
    }
  }

  // Arma la línea completa del archivo: CATEGORIA;id;valor1;valor2;...
  // Rechaza valores que romperían el formato (un ";" o un salto de línea).
  public static String armarLinea(Categoria categoria, int id, String[] valores) {
    String[] columnas = columnas(categoria);
    if (valores.length != columnas.length) {
      throw new IllegalArgumentException("Para " + categoria + " se esperaban "
          + columnas.length + " datos y hay " + valores.length);
    }
    StringBuilder linea = new StringBuilder(categoria.name()).append(';').append(id);
    for (int i = 0; i < valores.length; i++) {
      String valor = valores[i] == null ? "" : valores[i].trim();
      if (valor.contains(";") || valor.contains("\n") || valor.contains("\r")) {
        throw new IllegalArgumentException(
            "El campo " + columnas[i] + " no puede contener ';' ni saltos de línea");
      }
      linea.append(';').append(valor);
    }
    return linea.toString();
  }

  private static String texto(String valor) {
    return valor == null ? "" : valor;
  }

  private static String numero(Integer valor) {
    return valor == null ? "" : String.valueOf(valor);
  }

  private static String rareza(Rareza valor) {
    return valor == null ? "" : valor.name();
  }
}
