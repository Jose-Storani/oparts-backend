package com.oparts.service;

import com.oparts.model.Categoria;
import com.oparts.model.ElementoCatalogo;
import com.oparts.model.OPart;
import com.oparts.model.SteamPunk;
import com.oparts.repository.CatalogoRepository;
import com.oparts.repository.Rechazo;
import com.oparts.repository.ResultadoCarga;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

// Arma el reporte de la carga. NO imprime: devuelve las líneas de texto y
// la UI decide cómo mostrarlas. Decidir qué cuenta como "dato incompleto"
// es una regla del programa, por eso vive en el servicio.
public class InformeCarga {

  public List<String> generar(ResultadoCarga resultado, CatalogoRepository catalogo) {
    List<String> lineas = new ArrayList<>();

    lineas.add("Items cargados: " + resultado.getCargados().size()
        + " | Rechazados: " + resultado.getRechazos().size());

    lineas.add("");
    lineas.add("Por categoría:");
    for (Map.Entry<Categoria, Integer> par : catalogo.contarPorCategoria().entrySet()) {
      lineas.add("  " + par.getKey() + ": " + par.getValue());
    }

    lineas.add("");
    lineas.add("Avisos de datos incompletos (se cargaron igual):");
    lineas.add("  " + avisoOParts(catalogo));
    lineas.add("  " + avisoSteamPunk(catalogo));

    if (!resultado.getRechazos().isEmpty()) {
      lineas.add("");
      lineas.add("Items que NO se pudieron cargar:");
      for (Rechazo r : resultado.getRechazos()) {
        lineas.add("  Línea " + r.getNumeroLinea() + ": " + r.getMotivo());
        lineas.add("     " + recortar(r.getTexto(), 70));
      }
    }
    return lineas;
  }

  private String avisoOParts(CatalogoRepository catalogo) {
    int total = 0;
    int pendientes = 0;
    for (ElementoCatalogo e : catalogo.listarPorCategoria(Categoria.OPART)) {
      total++;
      // "instanceof OPart o": pregunta si es un OPart y, si lo es, lo deja en la variable o
      if (e instanceof OPart o && o.tieneDatosPendientes()) {
        pendientes++;
      }
    }
    return "O-Parts con afinidad, costo MP o rango sin completar: " + pendientes + " de " + total;
  }

  private String avisoSteamPunk(CatalogoRepository catalogo) {
    int total = 0;
    int sinRareza = 0;
    for (ElementoCatalogo e : catalogo.listarPorCategoria(Categoria.STEAMPUNK)) {
      total++;
      if (e instanceof SteamPunk s && !s.tieneRareza()) {
        sinRareza++;
      }
    }
    return "SteamPunk sin rareza: " + sinRareza + " de " + total;
  }

  private String recortar(String texto, int maximo) {
    if (texto.length() <= maximo) {
      return texto;
    }
    return texto.substring(0, maximo) + "...";
  }
}
