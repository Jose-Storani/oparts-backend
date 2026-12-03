package com.oparts.repository;

import com.oparts.model.Personaje;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

// Guarda los personajes en memoria y en personajes.txt cada cambio se escribe primero en el archivo y solo si eso sale bien se cambia la memoria (igual que el catalogo)
public class PersonajeRepository {
  private final List<Personaje> personajes;
  private final ArchivoPersonajes archivo;

  public PersonajeRepository(ArchivoPersonajes archivo, List<Personaje> existentes) {
    this.archivo = archivo;
    this.personajes = new ArrayList<>(existentes);
  }

  public Personaje guardar(Personaje p) {
    p.setId(proximoId());
    List<Personaje> nueva = new ArrayList<>(personajes);
    nueva.add(p);
    escribir(nueva);
    personajes.add(p);
    return p;
  }

  // Reemplaza el personaje que tiene el mismo id por la nueva modif
  public Personaje reemplazar(Personaje modificado) {
    int posicion = posicionDe(modificado.getId());
    List<Personaje> nueva = new ArrayList<>(personajes);
    nueva.set(posicion, modificado);
    escribir(nueva);
    personajes.set(posicion, modificado);
    return modificado;
  }

  public void eliminar(int id) {
    int posicion = posicionDe(id);
    List<Personaje> nueva = new ArrayList<>(personajes);
    nueva.remove(posicion);
    escribir(nueva);
    personajes.remove(posicion);
  }

  public List<Personaje> listarTodos() {
    return new ArrayList<>(personajes);
  }

  public Personaje buscarPorId(int id) {
    for (Personaje p : personajes) {
      if (p.getId() == id) {
        return p;
      }
    }
    return null;
  }

  // El proximo id libre --.el mayor que existe mas 1
  private int proximoId() {
    int mayor = 0;
    for (Personaje p : personajes) {
      if (p.getId() > mayor) {
        mayor = p.getId();
      }
    }
    return mayor + 1;
  }

  private int posicionDe(int id) {
    for (int i = 0; i < personajes.size(); i++) {
      if (personajes.get(i).getId() == id) {
        return i;
      }
    }
    throw new IllegalArgumentException("No existe un personaje con id " + id);
  }

  private void escribir(List<Personaje> lista) {
    try {
      archivo.guardarTodos(lista);
    } catch (IOException e) {
      throw new ErrorDeGuardado("No se pudo guardar en el archivo: " + e.getMessage(), e);
    }
  }
}
