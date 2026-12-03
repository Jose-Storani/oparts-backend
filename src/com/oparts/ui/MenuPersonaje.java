package com.oparts.ui;

import com.oparts.model.Estadistica;
import com.oparts.model.Personaje;
import com.oparts.service.PersonajeService;
import java.util.List;
import java.util.Scanner;


public class MenuPersonaje {
  private final PersonajeService servicio;
  private final Scanner scanner; // lo crea y lo cierra App

  public MenuPersonaje(PersonajeService servicio, Scanner scanner){
    this.servicio = servicio;
    this.scanner = scanner;
  }

   public void iniciar() {
    boolean ejecutando = true;

    while (ejecutando) {
      mostrarMenu();
      String opcion = scanner.nextLine().trim();

      try {
        switch (opcion) {
          case "1":
            crearPersonaje();
            break;
          case "2":
            listarPersonajes();
            break;
          case "3":
            verFicha();
            break;
          case "4":
            asignarEstadistica();
            break;
          case "0":
            ejecutando = false;
            System.out.println("Volviendo al menú principal...");
            break;
          default:
            System.out.println("Opción inválida");
        }
      } catch (IllegalArgumentException e) {
        System.out.println("Error: " + e.getMessage());
      } //enviado desde el constructor de Personaje, el servicio y las estadisticas
    }

  }

  private void mostrarMenu() {
    System.out.println("\n=== PERSONAJES ===");
    System.out.println("1. Crear personaje");
    System.out.println("2. Listar personajes");
    System.out.println("3. Ver ficha de un personaje");
    System.out.println("4. Asignar valor a una estadística");
    System.out.println("0. Volver al menú principal");
    System.out.print("Elegí una opción: ");
  }

  private void crearPersonaje() {
    System.out.print("Nombre: ");
    String nombre = scanner.nextLine();
    int edad = leerNumero("Edad: ");
    System.out.print("Clase: ");
    String clase = scanner.nextLine();

    Personaje creado = servicio.crearPersonaje(nombre, edad, clase);
    System.out.println("Personaje creado con id " + creado.getId() + ": " + creado);
  }

  private void listarPersonajes() {
    List<Personaje> personajes = servicio.listarPersonajes();

    if (personajes.isEmpty()) {
      System.out.println("No hay personajes cargados");
      return;
    }

    for (Personaje p : personajes) {
      System.out.println("#" + p.getId() + " " + p);
    }
  }

  private void verFicha() {
    int id = leerNumero("Id del personaje: ");
    Personaje p = servicio.obtenerPersonaje(id);

    mostrarEstadisticas(p, false);
  }

  //revisar metodo similar en el otro menu
  private int leerNumero(String mensaje) {
    System.out.print(mensaje);
    String texto = scanner.nextLine();

    try {
      return Integer.parseInt(texto.trim());
    } catch (NumberFormatException e) {
      throw new IllegalArgumentException("Tenés que ingresar un número entero");
    }
  }
//UNIFICAR MOSTRAR ESTADISTICAS CON UN METODO PARA NO REPETIR
  private void asignarEstadistica() {
  int id = leerNumero("Id del personaje: ");
  Personaje p = servicio.obtenerPersonaje(id);

    Estadistica[] estadisticas = Estadistica.values();
    System.out.println("Estadísticas de " + p.getNombre() + ":");
    mostrarEstadisticas(p, true);

  int numero = leerNumero("Elegí una estadística: ");
  if (numero < 1 || numero > estadisticas.length) {
    throw new IllegalArgumentException(
        "Elegí un número entre 1 y " + estadisticas.length);
  }
  Estadistica elegida = estadisticas[numero - 1];

  int valor = leerNumero("Nuevo valor para " + elegida + ": ");
  Personaje actualizado = servicio.asignarEstadistica(id, elegida, valor);

  System.out.println(elegida + " de " + actualizado.getNombre()
      + " ahora vale " + actualizado.getEstadistica(elegida));
}

private void mostrarEstadisticas(Personaje p, boolean numeradas) {
  Estadistica[] estadisticas = Estadistica.values();
  for (int i = 0; i < estadisticas.length; i++) {
    String numero = numeradas ? (i + 1) + ". " : "";
    System.out.println(numero + estadisticas[i] + ": " + p.getEstadistica(estadisticas[i]));
  }
}



}
