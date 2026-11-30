package com.oparts.repository;

import com.oparts.model.ElementoCatalogo;
import java.io.IOException;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

public class CargadorCatalogo {
  private final LectorCatalogo lector = new LectorCatalogo();
  private final ConversorCatalogo conversor = new ConversorCatalogo();

  public ResultadoCarga cargar(Path archivo) throws IOException {
    ResultadoCarga resultado = new ResultadoCarga();
    Map<Integer, Integer> lineaPorId = new HashMap<>();

    for (LineaCatalogo linea : lector.leer(archivo)) {
      try {
        ElementoCatalogo elemento = conversor.convertir(linea);

        Integer lineaAnterior = lineaPorId.get(elemento.getId());
        if (lineaAnterior != null) {
          throw new IllegalArgumentException(
              "El id " + elemento.getId() + " ya se usó en la línea " + lineaAnterior);
        }

        lineaPorId.put(elemento.getId(), linea.getNumero());
        resultado.agregarCargado(elemento);
      } catch (IllegalArgumentException e) {
        resultado.agregarRechazo(new Rechazo(linea.getNumero(), linea.getTexto(), e.getMessage()));
      }
    }
    return resultado;
  }
}
