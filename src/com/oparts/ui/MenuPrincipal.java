package com.oparts.ui;

import java.util.Scanner;


public class MenuPrincipal {
  private final MenuPersonaje menuPersonaje;
  private final MenuCatalogo menuCatalogo; // null si no se pudo cargar el catálogo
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
          menuPersonaje.iniciar();
          break;
        case "2":
          abrirCatalogo();
          break;
        case "0":
          ejecutando = false;
          System.out.println("Cerrando O-Parts...");
          break;
        default:
          System.out.println("Opción inválida");
      }
    }
  }

  private void mostrarMenu() {
    System.out.println("\n=== O-PARTS ===");
    System.out.println("1. Personajes");
    System.out.println("2. Catálogo de items");
    System.out.println("0. Salir");
    System.out.print("Elegí una opción: ");
  }

  private void abrirCatalogo() {
    if (menuCatalogo == null) {
      System.out.println("El catálogo no está disponible: no se pudo leer catalogo.txt al iniciar");
      return;
    }
    menuCatalogo.iniciar();
  }
}
