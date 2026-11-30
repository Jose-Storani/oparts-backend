package com.oparts.ui;

import com.oparts.model.Arma;
import com.oparts.model.ElementoCatalogo;
import com.oparts.model.Item;
import com.oparts.model.ItemConDescripcion;
import com.oparts.model.ItemConEfecto;
import com.oparts.model.ItemConRareza;
import com.oparts.model.Kundum;
import com.oparts.model.KundumItem;
import com.oparts.model.OPart;

// Arma el texto de la "ficha" de un item. Cómo se MUESTRA un item es asunto de la UI,
// por eso vive acá y no en el modelo.
public class DetalleItem {

  public String armar(ElementoCatalogo e) {
    StringBuilder texto = new StringBuilder();
    linea(texto, "ID", String.valueOf(e.getId()));
    linea(texto, "Categoría", e.getCategoria().name());
    linea(texto, "Nombre", e.getNombre());

    // Cada "if" pregunta "¿este item es de un tipo que tiene este dato?"
    if (e instanceof ItemConDescripcion d) {
      linea(texto, "Descripción", valor(d.getDescripcion()));
    }
    if (e instanceof ItemConEfecto x) {
      linea(texto, "Efecto", valor(x.getEfecto()));
    }
    if (e instanceof ItemConRareza r) {
      linea(texto, "Rareza", r.tieneRareza() ? r.getRareza().name() : "(sin definir)");
    }
    if (e instanceof OPart o) {
      linea(texto, "Afinidad", numero(o.getAfinidad()));
      linea(texto, "Costo MP", numero(o.getCostoMP()));
      linea(texto, "Rango", o.getRango() != null ? o.getRango().name() : "(sin completar)");
    }
    if (e instanceof Arma a) {
      linea(texto, "Tipo", a.getTipo().name());
      linea(texto, "Dificultad", String.valueOf(a.getDificultad()));
      linea(texto, "Daño", a.getDano());
      linea(texto, "Durabilidad", String.valueOf(a.getDurabilidad()));
      linea(texto, "Penalización", String.valueOf(a.getPenalizacion()));
    }
    if (e instanceof Kundum k) {
      linea(texto, "Tipo de Kundum", k.getTipo().getEtiqueta());
    }
    if (e instanceof KundumItem ki) { // los "Solo Kundum" no tienen precio ni rareza
      linea(texto, "Descripción", valor(ki.getDescripcion()));
      linea(texto, "Efecto", valor(ki.getEfecto()));
      linea(texto, "Precio", "no se vende (solo sale de un Kundum)");
    }
    if (e instanceof Item i) {
      linea(texto, "Precio", i.textoPrecio());
    }
    return texto.toString();
  }

  private void linea(StringBuilder texto, String etiqueta, String contenido) {
    texto.append(String.format("  %-16s %s%n", etiqueta + ":", contenido));
  }

  private String valor(String texto) {
    return (texto == null || texto.isBlank()) ? "(sin datos)" : texto;
  }

  private String numero(Integer n) {
    return n == null ? "(sin completar)" : String.valueOf(n);
  }
}
