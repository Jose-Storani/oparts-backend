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
            System.out.println("Volviendo al menu principal...");
            break;
          default:
            System.out.println("Opcion invalida");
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
    System.out.println("4. Asignar valor a una estadistica");
    System.out.println("0. Volver al menu principal");
    System.out.print("Elegi una opcion: ");
  }

  private void crearPersonaje() {
    //si pones vacio, te vuelve atras, es una forma de arrepentirse de la creacion
    //luego cada dato entra en validaciones
       String nombre = pedirNombre();
    if (nombre == null) {
      System.out.println("Creacion cancelada.");
      return;
    }
    int edad = pedirEdad();
    String clase = pedirClase();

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
    //cancela con 0
        int id = leerNumero("Id del personaje (0 para volver): ");
    if (id == 0) {
      return;
    }
    Personaje p = servicio.obtenerPersonaje(id);

    mostrarFicha(p);
  }

    private void mostrarFicha(Personaje p) {
    System.out.println("\n--- FICHA DE PERSONAJE ---");
    System.out.println("Id:     " + p.getId());
    System.out.println("Nombre: " + p.getNombre());
    System.out.println("Edad:   " + p.getEdad());
    System.out.println("Clase:  " + p.getClase());
    System.out.println("\nEstadisticas:");
    mostrarEstadisticas(p, false);
  }

  //revisar metodo similar en el otro menu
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

  // Devuelve null si dejan el nombre vacio (significa cancelar)
  private String pedirNombre() {
    while (true) {
      System.out.print("Nombre (Enter vacio para cancelar): ");
      String texto = scanner.nextLine();
      if (texto.isBlank()) {
        return null;
      }
      try {
        return Personaje.validarNombre(texto);
      } catch (IllegalArgumentException e) {
        System.out.println("Error: " + e.getMessage());
      }
    }
  }

    private int pedirEdad() {
    while (true) {
      int edad = leerNumero("Edad: ");
      try {
        return Personaje.validarEdad(edad);
      } catch (IllegalArgumentException e) {
        System.out.println("Error: " + e.getMessage());
      }
    }
  }

    private String pedirClase() {
    while (true) {
      System.out.print("Clase: ");
      try {
        return Personaje.validarClase(scanner.nextLine());
      } catch (IllegalArgumentException e) {
        System.out.println("Error: " + e.getMessage());
      }
    }
  }
//UNIFICAR MOSTRAR ESTADISTICAS CON UN METODO PARA NO REPETIR
  private void asignarEstadistica() {
      int id = leerNumero("Id del personaje (0 para volver): ");
    if (id == 0) {
      return;
    }
  Personaje p = servicio.obtenerPersonaje(id);

    Estadistica[] estadisticas = Estadistica.values();
    System.out.println("Estadisticas de " + p.getNombre() + ":");
    mostrarEstadisticas(p, true);

    //cancela con 0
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
