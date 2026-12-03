package com.oparts.model;

public class Personaje {
  // a futuro: indicar a que usuario pertenece el personaje
  private int id; // 0 significa "todavia no guardado"
  private String nombre;
  private int edad;
  private String clase; // a futuro sera una clase propia (nombre, descripcion, forma de ganar espiritu, atributos iniciales)
  private final Estadisticas estadisticas = new Estadisticas(); // siempre las mismas 6 estadisticas; sus valores suben con la experiencia

  public Personaje(String nombre, int edad, String clase) {
    this.nombre = validarNombre(nombre);
    this.edad = validarEdad(edad);
    this.clase = validarClase(clase);
  }

  
  public static String validarNombre(String nombre) {
    String limpio = Validaciones.textoConLetras(nombre,
        "El nombre no puede estar vacio", "El nombre tiene que contener letras");
    return sinSeparador(limpio, "El nombre");
  }

  public static int validarEdad(int edad) {
    if (edad < 1) {
      throw new IllegalArgumentException("La edad debe ser mayor a 0");
    }
    return edad;
  }

  public static String validarClase(String clase) {
    String limpio = Validaciones.textoConLetras(clase,
        "La clase no puede estar vacia", "La clase tiene que contener letras");
    return sinSeparador(limpio, "La clase");
  }

  // El ";" separa los campos en personajes.txt: si se colara en un texto, romperia el archivo
  private static String sinSeparador(String texto, String campo) {
    if (texto.contains(";")) {
      throw new IllegalArgumentException(campo + " no puede contener el simbolo ;");
    }
    return texto;
  }

  // --GETTERS ---
  public int getId() { return id; }

  public String getNombre() { return nombre; }

  public int getEdad() { return edad; }

  public String getClase() { return clase; }

  public int getEstadistica(Estadistica e) {
    return estadisticas.get(e);
  }

  // -SETTERS ----
  public void setId(int id) {
    if (this.id != 0) {
      throw new IllegalStateException("El personaje ya tiene un id asignado");
    }
    this.id = id;
  }

  public void setNombre(String nombre) {
    this.nombre = validarNombre(nombre);
  }

  public void setEdad(int edad) {
    this.edad = validarEdad(edad);
  }

  public void setClase(String clase) {
    this.clase = validarClase(clase);
  }

  public void setEstadistica(Estadistica e, int valor) {
    estadisticas.set(e, valor);
  }

  // Devuelve un personaje igual pero independiente. Sirve para probar un cambio
  // en la copia y guardarlo recien cuando se sabe que es valido.
  public Personaje copia() {
    Personaje otro = new Personaje(nombre, edad, clase);
    otro.id = id;
    for (Estadistica e : Estadistica.values()) {
      otro.setEstadistica(e, getEstadistica(e));
    }
    return otro;
  }

  @Override
  public String toString() {
    return nombre + " (" + clase + ", " + edad + " anios)";
  }
}
