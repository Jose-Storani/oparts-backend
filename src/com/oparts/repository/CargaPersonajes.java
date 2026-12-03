package com.oparts.repository;

import com.oparts.model.Personaje;
import java.util.ArrayList;
import java.util.List;

//mismo que en catalogo
public class CargaPersonajes {
  private final List<Personaje> personajes = new ArrayList<>();
  private final List<Rechazo> rechazos = new ArrayList<>();

  
  public void agregarPersonaje(Personaje personaje) {
    personajes.add(personaje);
  }

  public void agregarRechazo(Rechazo rechazo) {
    rechazos.add(rechazo);
  }

  public List<Personaje> getPersonajes() {
    return new ArrayList<>(personajes);
  }

  public List<Rechazo> getRechazos() {
    return new ArrayList<>(rechazos);
  }
}
