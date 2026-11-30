package com.oparts.repository;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;

// Escribe cambios en catalogo.txt tocando SOLO la línea afectada.
// Todo lo demás (comentarios, líneas con errores a propósito) queda exactamente igual.
public class ArchivoCatalogo {
  private final Path archivo;
  private final ConversorCatalogo conversor = new ConversorCatalogo();
  private boolean copiaDeSeguridadHecha = false;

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
    lineas.set(buscarLinea(lineas, id), lineaNueva);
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

  // Busca la línea VÁLIDA que tiene ese id (las que tienen errores se ignoran, igual que al cargar)
  private int buscarLinea(List<String> lineas, int id) {
    for (int i = 0; i < lineas.size(); i++) {
      String texto = lineas.get(i);
      if (i == 0 && texto.startsWith("﻿")) {
        texto = texto.substring(1);
      }
      if (texto.isBlank() || texto.startsWith("#")) {
        continue;
      }
      try {
        LineaCatalogo linea = new LineaCatalogo(i + 1, texto, texto.split(";", -1));
        if (conversor.convertir(linea).getId() == id) {
          return i;
        }
      } catch (IllegalArgumentException e) {
        // línea con errores: no es la que buscamos
      }
    }
    throw new ErrorDeGuardado("No se encontró en el archivo la línea del item " + id
        + ". ¿Se modificó el archivo mientras el programa estaba abierto?");
  }

  // Escribe en un archivo temporal y recién después lo reemplaza: si algo falla
  // a mitad de camino, el catálogo original no queda a medio escribir.
  private void escribir(List<String> lineas) throws IOException {
    hacerCopiaDeSeguridad();
    Path temporal = archivo.resolveSibling(archivo.getFileName() + ".tmp");
    Files.write(temporal, lineas, StandardCharsets.UTF_8);
    Files.move(temporal, archivo, StandardCopyOption.REPLACE_EXISTING);
  }

  // La primera vez que se modifica en esta ejecución, guarda catalogo.txt.bak
  private void hacerCopiaDeSeguridad() throws IOException {
    if (!copiaDeSeguridadHecha) {
      Path copia = archivo.resolveSibling(archivo.getFileName() + ".bak");
      Files.copy(archivo, copia, StandardCopyOption.REPLACE_EXISTING);
      copiaDeSeguridadHecha = true;
    }
  }
}
