package com.oparts.repository;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

// escribe cambios en catalogo.txt tocando SOLO la linea afectada
public class ArchivoCatalogo {
  private final Path archivo;
  private final ConversorCatalogo conversor = new ConversorCatalogo();
  

  public ArchivoCatalogo(Path archivo) {
    this.archivo = archivo;
  }

  public void agregar(String linea) throws IOException {
    List<String> lineas = leer();
    lineas.add(linea);
    escribir(lineas);
  }

  public void reemplazar(int id, String lineaNueva) throws IOException {
    List<String> lineas = leer();
    int posicion = buscarLinea(lineas, id);
    lineas.set(posicion, lineaNueva);
    escribir(lineas);
  }

  public void eliminar(int id) throws IOException {
    List<String> lineas = leer();
    lineas.remove(buscarLinea(lineas, id));
    escribir(lineas);
  }

  private List<String> leer() throws IOException {
    return new ArrayList<>(Files.readAllLines(archivo, StandardCharsets.UTF_8));
  }

  
  private int buscarLinea(List<String> lineas, int id) {
    for (int i = 0; i < lineas.size(); i++) {
      String texto = lineas.get(i);
      if (texto.isBlank() || texto.startsWith("#")) {
        continue;
      }
      try {
        LineaCatalogo linea = new LineaCatalogo(i + 1, texto, texto.split(";", -1));
        if (conversor.convertir(linea).getId() == id) {
          return i;
        }
      } catch (IllegalArgumentException e) {
        //se ignora la linea invalida
      }
    }
    throw new ErrorDeGuardado("No se encontro en el archivo la linea del item " + id);
  }

  private void escribir(List<String> lineas) throws IOException {
    Files.write(archivo, lineas, StandardCharsets.UTF_8);
  }


}
