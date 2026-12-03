package com.oparts.ui;

import com.oparts.model.Categoria;
import com.oparts.model.ElementoCatalogo;
import com.oparts.model.Rareza;
import com.oparts.model.Rol;
import com.oparts.repository.ErrorDeGuardado;
import com.oparts.service.AccesoService;
import com.oparts.service.CatalogoService;
import com.oparts.service.PermisoDenegadoException;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class MenuCatalogo {
  private static final int ITEMS_POR_PAGINA = 20;

  private final CatalogoService servicio;
  private final AccesoService acceso;
  private final List<String> informeCarga;
  private final int rechazados;
  private final DetalleItem detalle = new DetalleItem();
  private final Scanner scanner; 

  public MenuCatalogo(CatalogoService servicio, AccesoService acceso,
      List<String> informeCarga, int rechazados, Scanner scanner) {
    this.servicio = servicio;
    this.acceso = acceso;
    this.informeCarga = informeCarga;
    this.rechazados = rechazados;
    this.scanner = scanner;
  }

  public void iniciar() {
    System.out.println("=== CATÁLOGO O-PARTS ===");
    System.out.println(servicio.cantidad() + " items cargados"
        + (rechazados > 0 ? " (" + rechazados + " líneas con errores: ver opción 5)" : ""));

    boolean ejecutando = true;
    while (ejecutando) {
      mostrarMenu();
      int opcion = leerEntero("Opción: ");
      try {
        switch (opcion) {
          case 1 -> opcionListarPorCategoria();
          case 2 -> opcionBuscarPorNombre();
          case 3 -> opcionVerDetalle();
          case 4 -> opcionFiltrarPorRareza();
          case 5 -> opcionVerReporte();
          case 6 -> opcionModoAdmin();
          case 0 -> ejecutando = false;
          default -> System.out.println("Opción inválida");
        }
      } catch (IllegalArgumentException | PermisoDenegadoException | ErrorDeGuardado e) {
        // Las capas de abajo avisan con excepciones se convierten en un mensaje
        System.out.println("Error: " + e.getMessage());
      }
    }
    System.out.println("Volviendo al menú principal...");
  }

  private void mostrarMenu() {
    System.out.println("\n--- MENÚ ---");
    System.out.println("1. Listar items (por categoría o todos)");
    System.out.println("2. Buscar por nombre");
    System.out.println("3. Ver detalle de un item (por id)");
    System.out.println("4. Filtrar por rareza");
    System.out.println("5. Ver reporte de carga del archivo");
    System.out.println("6. Modo administrador (agregar / editar / eliminar)");
    System.out.println("0. Volver al menú principal");
  }

  // consultas

  private void opcionListarPorCategoria() {
    Categoria[] categorias = Categoria.values();
    mostrarCategorias(categorias);
    int todos = categorias.length + 1;
    System.out.println(todos + ". TODOS (" + servicio.cantidad() + ")");
    System.out.println("0. Volver");

    int eleccion = leerEnRango("Categoría: ", 0, todos);
    if (eleccion == 0) {
      return;
    }
    if (eleccion < 1 || eleccion > todos) {
      throw new IllegalArgumentException("Esa opción no existe");
    }
    List<ElementoCatalogo> lista = (eleccion == todos)
        ? servicio.listarTodos()
        : servicio.listarPorCategoria(categorias[eleccion - 1]);
    mostrarPaginado(lista);
  }

  private void opcionBuscarPorNombre() {
    System.out.print("Texto a buscar (sin importar tildes ni mayúsculas): ");
    String texto = scanner.nextLine();
    List<ElementoCatalogo> lista = servicio.buscarPorNombre(texto);
    if (lista.isEmpty()) {
      System.out.println("No se encontraron items con ese nombre");
    } else {
      mostrarPaginado(lista);
    }
  }

  private void opcionVerDetalle() {
        int id = leerEntero("Id del item (0 para volver): ");
    if (id == 0) {                                          
      return;
    }
    ElementoCatalogo item = servicio.obtenerItem(id); // si no existe, lanza el error que atrapa iniciar()
    System.out.println();
    System.out.print(detalle.armar(item));
  }

  private void opcionFiltrarPorRareza() {
      Rareza rareza = null;
    while (rareza == null) {
      System.out.print("Rareza (E, D, C, B, A, S, SS, SSS; Enter para volver): ");
      String texto = scanner.nextLine();
      if (texto.isBlank()) {
        return;
      }
      try {
        rareza = Rareza.desdeTexto(texto);
      } catch (IllegalArgumentException e) {
        System.out.println("Error: " + e.getMessage());
      }
    } 
    List<ElementoCatalogo> lista = servicio.listarPorRareza(rareza);
    if (lista.isEmpty()) {
      System.out.println("No hay items con rareza " + rareza);
    } else {
      mostrarPaginado(lista);
    }
  }

  private void opcionVerReporte() {
    System.out.println();
    for (String linea : informeCarga) {
      System.out.println(linea);
    }
  }

  // solo admin

  private void opcionModoAdmin() {
    System.out.print("Clave de administrador: ");
    Rol rol = acceso.iniciarSesionAdmin(scanner.nextLine()); // clave incorrecta: lanza el error que atrapa iniciar()
    System.out.println("Modo administrador activado.");

    boolean enAdmin = true;
    while (enAdmin) {
      System.out.println("\n--- MODO ADMINISTRADOR ---");
      System.out.println("1. Agregar un item");
      System.out.println("2. Editar un item");
      System.out.println("3. Eliminar un item");
      System.out.println("0. Volver al menú (salir del modo administrador)");
      int opcion = leerEntero("Opción admin: ");
      try {
        switch (opcion) {
          case 1 -> agregarItem(rol);
          case 2 -> editarItem(rol);
          case 3 -> eliminarItem(rol);
          case 0 -> enAdmin = false;
          default -> System.out.println("Opción inválida");
        }
      } catch (IllegalArgumentException | PermisoDenegadoException | ErrorDeGuardado e) {
        //no sale de modo admin, devuelve al otro menu
        System.out.println("Error: " + e.getMessage() + "\nNo se guardó ningún cambio.");
      }
    }
    System.out.println("Saliste del modo administrador.");
  }

   private void agregarItem(Rol rol) {
    Categoria categoria = elegirCategoria();
    if (categoria == null) {
      return;
    }
    String[] columnas = servicio.columnasDe(categoria);
    String[] valores = null; // todavía no se escribió nada

    System.out.println("Datos del nuevo " + categoria + " (Enter deja vacío un dato opcional):");
    ElementoCatalogo nuevo = null;
    while (nuevo == null) {
      valores = pedirValores(categoria, columnas, valores);
      try {
        nuevo = servicio.agregar(rol, categoria, valores);
      } catch (IllegalArgumentException e) {
        System.out.println("Error: " + e.getMessage());
        if (!confirmar("¿Corregir los datos? (s/n): ")) {
          System.out.println("No se guardó ningún cambio.");
          return;
        }
        System.out.println("Enter conserva lo que escribiste. Escribí - para dejar un dato vacío.");
      }
    }
    System.out.println("\nItem agregado y guardado en el archivo:");
    System.out.print(detalle.armar(nuevo));
  }

  //corregido que no se permitia volver en caso de no saber el id del item
  private void editarItem(Rol rol) {
        int id = leerEntero("Id del item (0 para volver): ");
    if (id == 0) {                                          
      return;
    }
    ElementoCatalogo item = servicio.obtenerItem(id);
    String[] columnas = servicio.columnasDe(item.getCategoria());
    String[] valores = servicio.valoresActuales(rol, id);

    System.out.println("Editando " + item);
    System.out.println("Enter conserva el valor actual. Escribí - para dejar un dato vacío.");
    ElementoCatalogo editado = null;
    while (editado == null) {
      valores = pedirValores(item.getCategoria(), columnas, valores);
      try {
        editado = servicio.editar(rol, id, valores);
      } catch (IllegalArgumentException e) {
        System.out.println("Error: " + e.getMessage());
        if (!confirmar("¿Corregir los datos? (s/n): ")) {
          System.out.println("No se guardó ningún cambio.");
          return;
        }
      }
    }
    System.out.println("\nItem actualizado y guardado en el archivo:");
    System.out.print(detalle.armar(editado));
  }

  private void eliminarItem(Rol rol) {
        int id = leerEntero("Id del item (0 para volver): ");  
    if (id == 0) {                                          
      return;
    }
    ElementoCatalogo item = servicio.obtenerItem(id);
    System.out.println();
    System.out.print(detalle.armar(item));
    if (confirmar("¿Eliminar este item definitivamente? (s/n): ")) {
      servicio.eliminar(rol, id);
      System.out.println("Item eliminado del catálogo y del archivo.");
    } else {
      System.out.println("No se eliminó nada.");
    }
  }

   private String[] pedirValores(Categoria categoria, String[] columnas, String[] anteriores) {
    String[] valores = new String[columnas.length];
    for (int i = 0; i < columnas.length; i++) {
      String anterior = (anteriores == null) ? "" : anteriores[i];
      String sugerencia = anterior.isEmpty() ? "" : " [" + anterior + "]";
      System.out.print("  " + columnas[i] + ayuda(categoria, columnas[i]) + sugerencia + ": ");
      String entrada = scanner.nextLine();
      if (entrada.isBlank()) {
        valores[i] = anterior;
      } else if (entrada.trim().equals("-")) {
        valores[i] = "";
      } else {
        valores[i] = entrada;
      }
    }
    return valores;
  }

  private boolean confirmar(String mensaje) {
    System.out.print(mensaje);
    return scanner.nextLine().trim().equalsIgnoreCase("s");
  }

  // Pide un número y repite hasta que esté entre minimo y maximo
  private int leerEnRango(String mensaje, int minimo, int maximo) {
    while (true) {
      int numero = leerEntero(mensaje);
      if (numero >= minimo && numero <= maximo) {
        return numero;
      }
      System.out.println("Elegí un número entre " + minimo + " y " + maximo);
    }
  }

  // Aclaraciones que se muestran junto a cada dato que se pide
  private String ayuda(Categoria categoria, String columna) {
    switch (columna) {
      case "rareza":
        return " (E, D, C, B, A, S, SS, SSS)";
      case "rango":
        return " (E, D, C, B, A, S, SS, SSS; opcional)";
      case "afinidad":
        return " (1 a 100; opcional)";
      case "costo MP":
        return " (mayor a 0; opcional)";
      case "tipo":
        return categoria == Categoria.ARMA ? " (T1, T2, T3)" : " (Bronce, Plata, Oro, Antigua)";
      case "penalización":
        return " (número negativo)";
      default:
        return "";
    }
  }


  private void mostrarCategorias(Categoria[] categorias) {
    Map<Categoria, Integer> cuentas = servicio.contarPorCategoria();
    for (int i = 0; i < categorias.length; i++) {
      System.out.println((i + 1) + ". " + categorias[i] + " (" + cuentas.get(categorias[i]) + ")");
    }
  }

  // Pide elegir una categora de la list devuelve null si elige 0 
  private Categoria elegirCategoria() {
    Categoria[] categorias = Categoria.values();
    mostrarCategorias(categorias);
    System.out.println("0. Volver");

        int eleccion = leerEnRango("Categoría: ", 0, categorias.length);
    if (eleccion == 0) {
      return null;
    }
    return categorias[eleccion - 1];
  }

  //mostrar un numero determino de items, 
  private void mostrarPaginado(List<ElementoCatalogo> lista) {
    for (int i = 0; i < lista.size(); i++) {
      System.out.println(lista.get(i));
      boolean finDePagina = (i + 1) % ITEMS_POR_PAGINA == 0 && i + 1 < lista.size();
      if (finDePagina) {
        System.out.print("-- " + (i + 1) + " de " + lista.size()
            + " -- Enter para seguir, q para volver: ");
        if (scanner.nextLine().trim().equalsIgnoreCase("q")) {
          return;
        }
      }
    }
    System.out.println("Total: " + lista.size());
  }

  // Pide un número y repite hasta que el texto escrito realmente sea un entero
  private int leerEntero(String mensaje) {
    while (true) {
      System.out.print(mensaje);
      String texto = scanner.nextLine().trim();
      try {
        return Integer.parseInt(texto);
      } catch (NumberFormatException e) {
        System.out.println("Tenés que ingresar un número entero (escribiste \"" + texto + "\")");
      }
    }
  }
}
