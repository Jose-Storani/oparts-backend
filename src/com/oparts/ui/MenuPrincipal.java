package com.oparts.ui;

import java.util.Scanner;

// Primer menu del programa: deriva a personajes o al catalogo y vuelve cuando terminan
public class MenuPrincipal {
  private final MenuPersonaje menuPersonaje; // null si no se pudo leer personajes.txt
  private final MenuCatalogo menuCatalogo; // null si no se pudo cargar el catalogo
  private final Scanner scanner;

  public MenuPrincipal(MenuPersonaje menuPersonaje, MenuCatalogo menuCatalogo, Scanner scanner) {
    this.menuPersonaje = menuPersonaje;
    this.menuCatalogo = menuCatalogo;
    this.scanner = scanner;
  }

  public void iniciar() {
    boolean ejecutando = true;

    while (ejecutando) {
      mostrarMenu();
      String opcion = scanner.nextLine().trim();

      switch (opcion) {
        case "1":
          abrirPersonajes();
          break;
        case "2":
          abrirCatalogo();
          break;
        case "0":
          ejecutando = false;
          System.out.println("Cerrando O-Parts...");
          break;
        default:
          System.out.println("Opcion invalida");
      }
    }
  }

  private void mostrarMenu() {
    System.out.println("\n=== O-PARTS ===");
    System.out.println("1. Personajes");
    System.out.println("2. Catalogo de items");
    System.out.println("0. Salir");
    System.out.print("Elegi una opcion: ");
  }

  private void abrirPersonajes() {
    if (menuPersonaje == null) {
      System.out.println("Los personajes no estan disponibles: no se pudo leer personajes.txt al iniciar.");
      return;
    }
    menuPersonaje.iniciar();
  }

  private void abrirCatalogo() {
    if (menuCatalogo == null) {
      System.out.println("El catalogo no esta disponible: no se pudo leer catalogo.txt al iniciar.");
      return;
    }
    menuCatalogo.iniciar();
  }
}
