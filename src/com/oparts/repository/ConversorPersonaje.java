package com.oparts.repository;

import com.oparts.model.Estadistica;
import com.oparts.model.Personaje;


// Formato: id;nombre;edad;clase;FUERZA;DESTREZA;VOLUNTAD;ASTUCIA;PERCEPCION;CARISMA
// (las estadisticas van siempre en el orden del enum Estadistica)
//a futuro, el numero 4 deberia ser una variable que cuente la cantidad de atributos de la clase Personaje, ahora esta magico
public class ConversorPersonaje {
  private static final int CAMPOS_ESPERADOS = 4 + Estadistica.values().length;

  public String personajeATexto(Personaje p) {
    StringBuilder linea = new StringBuilder();
    linea.append(p.getId()).append(';')
        .append(p.getNombre()).append(';')
        .append(p.getEdad()).append(';')
        .append(p.getClase());
    for (Estadistica e : Estadistica.values()) {
      linea.append(';').append(p.getEstadistica(e));
    }
    return linea.toString();
  }

  // Lanza IllegalArgumentException si la linea no es valida
  public Personaje texotAPersonaje(LineaCatalogo linea) {
    String[] c = linea.getCampos();
    if (c.length != CAMPOS_ESPERADOS) {
      throw new IllegalArgumentException(
          "Se esperaban " + CAMPOS_ESPERADOS + " campos y hay " + c.length);
    }

    int id = ConversorCatalogo.entero(c[0], "id");
    if (id < 1) {
      throw new IllegalArgumentException("El id debe ser mayor a 0");
    }
    
    Personaje p = new Personaje(c[1], ConversorCatalogo.entero(c[2], "edad"), c[3]);
    p.setId(id);

    Estadistica[] estadisticas = Estadistica.values();
    for (int i = 0; i < estadisticas.length; i++) {
      String campo = estadisticas[i].name().toLowerCase();
      p.setEstadistica(estadisticas[i], ConversorCatalogo.entero(c[4 + i], campo));
    }
    return p;
  }
}
