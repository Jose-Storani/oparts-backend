package com.oparts.model;

public class Personaje {
  // a futuro: indicar a qué usuario pertenece el personaje
  private int id; // 0 significa todavia no guardado
  private String nombre;
  private int edad;
  private String clase; // a futuro será una clase propia (nombre, descripción, forma de ganar espíritu, atributos iniciales); un personaje podrá cambiar de clase e incluso tener dos
  private final Estadisticas estadisticas = new Estadisticas(); // siempre las mismas 6 estadísticas. Existen subestadísticas derivadas, pero eso es más adelante.

  public Personaje(String nombre, int edad, String clase) {
    this.nombre = validarNombre(nombre);
    this.edad = validarEdad(edad);
    this.clase = validarClase(clase);
  }

   public static String validarNombre(String nombre) {
    return Validaciones.textoNoVacio(nombre, "El nombre no puede estar vacío");
  }

  public static int validarEdad(int edad) {
    if (edad < 1) {
      throw new IllegalArgumentException("La edad debe ser mayor a 0");
    }
    return edad;
  }

  public static String validarClase(String clase) {
    return Validaciones.textoNoVacio(clase, "La clase no puede estar vacía");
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

  public void setClase(String clase) {
    this.clase = validarClase(clase);
  }

  public void setEstadistica(Estadistica e, int valor) {
    estadisticas.set(e, valor);
  }



  @Override
  public String toString() {
    return nombre + " (" + clase + ", " + edad + " años)";
  }



}