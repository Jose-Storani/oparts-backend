package com.oparts.repository;

import com.oparts.model.ElementoCatalogo;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ResultadoCarga {
  private final List<ElementoCatalogo> cargados = new ArrayList<>();
  private final List<Rechazo> rechazos = new ArrayList<>();

  
  void agregarCargado(ElementoCatalogo elemento) {
    cargados.add(elemento);
  }

  void agregarRechazo(Rechazo rechazo) {
    rechazos.add(rechazo);
  }

  public List<ElementoCatalogo> getCargados() {
    return Collections.unmodifiableList(cargados);
  }

  public List<Rechazo> getRechazos() {
    return Collections.unmodifiableList(rechazos);
  }
}