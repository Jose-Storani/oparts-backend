package com.oparts;

import com.oparts.repository.CargadorCatalogo;
import com.oparts.repository.Rechazo;
import com.oparts.repository.ResultadoCarga;
import java.io.IOException;
import java.nio.file.Path;

public class PruebaCargador {
  public static void main(String[] args) throws IOException {
    mostrar("catalogo.txt");
    mostrar("catalogo_prueba.txt");
  }

  private static void mostrar(String archivo) throws IOException {
    CargadorCatalogo cargador = new CargadorCatalogo();
    ResultadoCarga resultado = cargador.cargar(Path.of(archivo));

    System.out.println("\n=== " + archivo + " ===");
    System.out.println("Cargados: " + resultado.getCargados().size());
    System.out.println("Rechazados: " + resultado.getRechazos().size());

    for (Rechazo r : resultado.getRechazos()) {
      System.out.println("  Línea " + r.getNumeroLinea() + ": " + r.getMotivo());
      System.out.println("     " + recortar(r.getTexto(), 70));
    }
  }

  private static String recortar(String texto, int maximo) {
    if (texto.length() <= maximo) {
      return texto;
    }
    return texto.substring(0, maximo) + "...";
  }
}
