package com.oparts.repository;

import com.oparts.model.ElementoCatalogo;
import java.util.ArrayList;
import java.util.List;

public class ResultadoCarga {
  private final List<ElementoCatalogo> cargados = new ArrayList<>();
  private final List<Rechazo> rechazos = new ArrayList<>();

  public void agregarCargado(ElementoCatalogo elemento) {
    cargados.add(elemento);
  }

  public void agregarRechazo(Rechazo rechazo) {
    rechazos.add(rechazo);
  }

  public List<ElementoCatalogo> getCargados() {
    return new ArrayList<>(cargados);
  }

  public List<Rechazo> getRechazos() {
    return new ArrayList<>(rechazos);
  }
}
