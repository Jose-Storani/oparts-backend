package com.oparts.ui;

import com.oparts.model.Estadistica;
import com.oparts.model.Personaje;
import com.oparts.repository.ErrorDeGuardado;
import com.oparts.service.PersonajeService;
import java.util.List;
import java.util.Scanner;


public class MenuPersonaje {
  private final PersonajeService servicio;
  private final Scanner scanner; 

  public MenuPersonaje(PersonajeService servicio, Scanner scanner) {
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
          case "5":
            modificarPersonaje();
            break;
          case "6":
            eliminarPersonaje();
            break;
          case "0":
            ejecutando = false;
            System.out.println("Volviendo al menu principal...");
            break;
          default:
            System.out.println("Opcion invalida");
        }
      } catch (IllegalArgumentException | ErrorDeGuardado e) {
        System.out.println("Error: " + e.getMessage());
      }
    }

    
  }

  private void mostrarMenu() {
    System.out.println("\n=== PERSONAJES ===");
    System.out.println("1. Crear personaje");
    System.out.println("2. Listar personajes");
    System.out.println("3. Ver ficha de un personaje");
    System.out.println("4. Asignar valor a una estadistica");
    System.out.println("5. Modificar nombre, edad o clase de un personaje");
    System.out.println("6. Eliminar personaje");
    System.out.println("0. Volver al menu principal");
    System.out.print("Elegi una opcion: ");
  }

  // OPCIONES 

  private void crearPersonaje() {
    String nombre = pedirNombre(null);
    if (nombre == null) {
      System.out.println("Creacion cancelada.");
      return;
    }
    int edad = pedirEdad(0);
    String clase = pedirClase(null);

    Personaje creado = servicio.crearPersonaje(nombre, edad, clase);
    System.out.println("Personaje creado y guardado con id " + creado.getId() + ": " + creado);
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
    int id = leerNumero("Id del personaje (0 para volver): ");
    if (id == 0) {
      return;
    }
    mostrarFicha(servicio.obtenerPersonaje(id));
  }

  private void asignarEstadistica() {
    int id = leerNumero("Id del personaje (0 para volver): ");
    if (id == 0) {
      return;
    }
    Personaje p = servicio.obtenerPersonaje(id);

    System.out.println("Estadisticas de " + p.getNombre() + ":");
    mostrarEstadisticas(p, true);

    Estadistica[] estadisticas = Estadistica.values();
    int numero = leerNumeroEnRango("Elegi una estadistica (0 para volver): ", 0, estadisticas.length);
    if (numero == 0) {
      return;
    }
    Estadistica elegida = estadisticas[numero - 1];

    Personaje actualizado = null;
    while (actualizado == null) {
      int valor = leerNumero("Nuevo valor para " + elegida + ": ");
      try {
        actualizado = servicio.asignarEstadistica(id, elegida, valor);
      } catch (IllegalArgumentException e) {
        System.out.println("Error: " + e.getMessage());
      }
    }

    System.out.println(elegida + " de " + actualizado.getNombre()
        + " ahora vale " + actualizado.getEstadistica(elegida) + " (guardado)");
  }

  private void modificarPersonaje() {
    int id = leerNumero("Id del personaje a modificar (0 para volver): ");
    if (id == 0) {
      return;
    }
    Personaje p = servicio.obtenerPersonaje(id);

    System.out.println("Modificando " + p);
    System.out.println("Enter conserva el valor actual.");
    String nombre = pedirNombre(p.getNombre());
    int edad = pedirEdad(p.getEdad());
    String clase = pedirClase(p.getClase());

    Personaje actualizado = servicio.modificarPersonaje(id, nombre, edad, clase);
    System.out.println("Personaje actualizado y guardado:");
    mostrarFicha(actualizado);
  }

  private void eliminarPersonaje() {
    int id = leerNumero("Id del personaje a eliminar (0 para volver): ");
    if (id == 0) {
      return;
    }
    Personaje p = servicio.obtenerPersonaje(id);

    mostrarFicha(p);
    if (confirmar("Eliminar este personaje definitivamente? (s/n): ")) {
      servicio.eliminarPersonaje(id);
      System.out.println("Personaje eliminado.");
    } else {
      System.out.println("No se elimino nada.");
    }
  }

  // AYUDAS DE PANTALLA 

  private void mostrarFicha(Personaje p) {
    System.out.println("\n--- FICHA DE PERSONAJE ---");
    System.out.println("Id:     " + p.getId());
    System.out.println("Nombre: " + p.getNombre());
    System.out.println("Edad:   " + p.getEdad());
    System.out.println("Clase:  " + p.getClase());
    System.out.println("\nEstadisticas:");
    mostrarEstadisticas(p, false);
  }

  private void mostrarEstadisticas(Personaje p, boolean numeradas) {
    Estadistica[] estadisticas = Estadistica.values();
    for (int i = 0; i < estadisticas.length; i++) {
      String numero = numeradas ? (i + 1) + ". " : "";
      System.out.println(numero + estadisticas[i] + ": " + p.getEstadistica(estadisticas[i]));
    }
  }

  
  private String pedirNombre(String actual) {
    while (true) {
      String ayuda = (actual == null) ? " (Enter vacio para cancelar)" : " [" + actual + "]";
      System.out.print("Nombre" + ayuda + ": ");
      String texto = scanner.nextLine();
      if (texto.isBlank()) {
        return actual;
      }
      try {
        return Personaje.validarNombre(texto);
      } catch (IllegalArgumentException e) {
        System.out.println("Error: " + e.getMessage());
      }
    }
  }

  
  private int pedirEdad(int actual) {
    while (true) {
      String ayuda = (actual == 0) ? "" : " [" + actual + "]";
      System.out.print("Edad" + ayuda + ": ");
      String texto = scanner.nextLine().trim();
      if (texto.isEmpty() && actual != 0) {
        return actual;
      }
      try {
        return Personaje.validarEdad(Integer.parseInt(texto));
      } catch (NumberFormatException e) {
        
        System.out.println("Tenes que ingresar un numero entero (escribiste \"" + texto + "\")");
      } catch (IllegalArgumentException e) {
        System.out.println("Error: " + e.getMessage());
      }
    }
  }

  
  private String pedirClase(String actual) {
    while (true) {
      String ayuda = (actual == null) ? "" : " [" + actual + "]";
      System.out.print("Clase" + ayuda + ": ");
      String texto = scanner.nextLine();
      if (texto.isBlank() && actual != null) {
        return actual;
      }
      try {
        return Personaje.validarClase(texto);
      } catch (IllegalArgumentException e) {
        System.out.println("Error: " + e.getMessage());
      }
    }
  }

  
  private int leerNumero(String mensaje) {
    while (true) {
      System.out.print(mensaje);
      String texto = scanner.nextLine().trim();
      try {
        return Integer.parseInt(texto);
      } catch (NumberFormatException e) {
        System.out.println("Tenes que ingresar un numero entero (escribiste \"" + texto + "\")");
      }
    }
  }

  
  private int leerNumeroEnRango(String mensaje, int minimo, int maximo) {
    while (true) {
      int numero = leerNumero(mensaje);
      if (numero >= minimo && numero <= maximo) {
        return numero;
      }
      System.out.println("Elegi un numero entre " + minimo + " y " + maximo);
    }
  }

  private boolean confirmar(String mensaje) {
    System.out.print(mensaje);
    return scanner.nextLine().trim().equalsIgnoreCase("s");
  }
}
