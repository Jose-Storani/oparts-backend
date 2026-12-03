package com.oparts.repository;

import com.oparts.model.Estadistica;
import com.oparts.model.Personaje;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// Lee y escribe personajes.txt
public class ArchivoPersonajes {
  private final Path archivo;
  private final LectorCatalogo lector = new LectorCatalogo(); //como el formato es el mismo que el catalogo, uso el mismo lector
  private final ConversorPersonaje conversor = new ConversorPersonaje();
  // Lineas que no se pudieron cargar: se vuelven a escribir sin tocar para no perderlas
  private final List<String> lineasConErrores = new ArrayList<>();

  public ArchivoPersonajes(Path archivo) {
    this.archivo = archivo;
  }

  // Si el archivo todavia no existe (primera vez) no es un error: simplemente no hay personajes.
  public CargaPersonajes cargar() throws IOException {
    CargaPersonajes carga = new CargaPersonajes();
    lineasConErrores.clear();
    if (!Files.exists(archivo)) {
      return carga;
    }

    Map<Integer, Integer> lineaPorId = new HashMap<>();
    for (LineaCatalogo linea : lector.leer(archivo)) {
      try {
        Personaje p = conversor.texotAPersonaje(linea);

        Integer lineaAnterior = lineaPorId.get(p.getId());
        if (lineaAnterior != null) {
          throw new IllegalArgumentException(
              "El id " + p.getId() + " ya se uso en la linea " + lineaAnterior);
        }

        lineaPorId.put(p.getId(), linea.getNumero());
        carga.agregarPersonaje(p);
      } catch (IllegalArgumentException e) {
        carga.agregarRechazo(new Rechazo(linea.getNumero(), linea.getTexto(), e.getMessage()));
        lineasConErrores.add(linea.getTexto());
      }
    }
    return carga;
  }

  // Escribe en un archivo temporal y recien despues lo mueve sobre el real: si algo
  // falla a mitad de camino, el archivo original no queda a medias.
  public void guardarTodos(List<Personaje> personajes) throws IOException {
    List<String> lineas = new ArrayList<>();
    lineas.add("# Personajes de O-Parts");
    lineas.add("# " + encabezado());
    for (Personaje p : personajes) {
      lineas.add(conversor.personajeATexto(p));
    }
    if (!lineasConErrores.isEmpty()) {
      lineas.add("");
      lineas.add("# Lineas con errores: ");
      lineas.addAll(lineasConErrores);
    }

    Path temporal = archivo.resolveSibling(archivo.getFileName() + ".tmp");
    Files.write(temporal, lineas, StandardCharsets.UTF_8);
    Files.move(temporal, archivo, StandardCopyOption.REPLACE_EXISTING);
  }

  private String encabezado() {
    StringBuilder texto = new StringBuilder("id;nombre;edad;clase");
    for (Estadistica e : Estadistica.values()) {
      texto.append(';').append(e.name());
    }
    return texto.toString();
  }
}
