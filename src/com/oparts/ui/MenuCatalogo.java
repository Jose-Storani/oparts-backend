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

// Menú del catálogo. Solo lee, imprime y llama a los servicios.
// Todos pueden consultar; la opción 6 pide la clave de administrador para modificar.
public class MenuCatalogo {
  private static final int ITEMS_POR_PAGINA = 20;

  private final CatalogoService servicio;
  private final AccesoService acceso;
  private final List<String> informeCarga;
  private final int rechazados;
  private final DetalleItem detalle = new DetalleItem();
  private final Scanner scanner = new Scanner(System.in);

  public MenuCatalogo(CatalogoService servicio, AccesoService acceso,
      List<String> informeCarga, int rechazados) {
    this.servicio = servicio;
    this.acceso = acceso;
    this.informeCarga = informeCarga;
    this.rechazados = rechazados;
  }

  public void ejecutar() {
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
        // Las capas de abajo avisan con excepciones; acá se convierten en un mensaje
        System.out.println("Error: " + e.getMessage());
      }
    }
    System.out.println("Hasta luego.");
  }

  private void mostrarMenu() {
    System.out.println("\n--- MENÚ ---");
    System.out.println("1. Listar items (por categoría o todos)");
    System.out.println("2. Buscar por nombre");
    System.out.println("3. Ver detalle de un item (por id)");
    System.out.println("4. Filtrar por rareza");
    System.out.println("5. Ver reporte de carga del archivo");
    System.out.println("6. Modo administrador (agregar / editar / eliminar)");
    System.out.println("0. Salir");
  }

  // ======================= CONSULTAS =======================

  private void opcionListarPorCategoria() {
    Categoria[] categorias = Categoria.values();
    mostrarCategorias(categorias);
    int todos = categorias.length + 1;
    System.out.println(todos + ". TODOS (" + servicio.cantidad() + ")");
    System.out.println("0. Volver");

    int eleccion = leerEntero("Categoría: ");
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
    int id = leerEntero("Id del item: ");
    ElementoCatalogo item = servicio.obtenerItem(id); // si no existe, lanza el error que atrapa ejecutar()
    System.out.println();
    System.out.print(detalle.armar(item));
  }

  private void opcionFiltrarPorRareza() {
    System.out.print("Rareza (E, D, C, B, A, S, SS, SSS): ");
    Rareza rareza = Rareza.desde(scanner.nextLine()); // si es inválida, lanza el error que atrapa ejecutar()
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

  // ======================= MODO ADMINISTRADOR =======================

  private void opcionModoAdmin() {
    System.out.print("Clave de administrador: ");
    Rol rol = acceso.iniciarSesionAdmin(scanner.nextLine()); // clave incorrecta: lanza el error que atrapa ejecutar()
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
        // Un error acá NO saca al admin de su modo: vuelve a este menú y no se guardó nada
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
    String[] valores = new String[columnas.length];

    System.out.println("Datos del nuevo " + categoria + " (Enter deja vacío un dato opcional):");
    for (int i = 0; i < columnas.length; i++) {
      System.out.print("  " + columnas[i] + ayuda(categoria, columnas[i]) + ": ");
      valores[i] = scanner.nextLine();
    }

    ElementoCatalogo nuevo = servicio.agregar(rol, categoria, valores);
    System.out.println("\nItem agregado y guardado en el archivo:");
    System.out.print(detalle.armar(nuevo));
  }

  private void editarItem(Rol rol) {
    int id = leerEntero("Id del item a editar: ");
    ElementoCatalogo item = servicio.obtenerItem(id);
    String[] columnas = servicio.columnasDe(item.getCategoria());
    String[] actuales = servicio.valoresActuales(rol, id);
    String[] nuevos = new String[columnas.length];

    System.out.println("Editando " + item);
    System.out.println("Enter conserva el valor actual. Escribí - para dejar un dato vacío.");
    for (int i = 0; i < columnas.length; i++) {
      System.out.print("  " + columnas[i] + " [" + actuales[i] + "]: ");
      String entrada = scanner.nextLine();
      if (entrada.isBlank()) {
        nuevos[i] = actuales[i];
      } else if (entrada.trim().equals("-")) {
        nuevos[i] = "";
      } else {
        nuevos[i] = entrada;
      }
    }

    ElementoCatalogo editado = servicio.editar(rol, id, nuevos);
    System.out.println("\nItem actualizado y guardado en el archivo:");
    System.out.print(detalle.armar(editado));
  }

  private void eliminarItem(Rol rol) {
    int id = leerEntero("Id del item a eliminar: ");
    ElementoCatalogo item = servicio.obtenerItem(id);
    System.out.println();
    System.out.print(detalle.armar(item));
    System.out.print("¿Eliminar este item definitivamente? (s/n): ");
    if (scanner.nextLine().trim().equalsIgnoreCase("s")) {
      servicio.eliminar(rol, id);
      System.out.println("Item eliminado del catálogo y del archivo.");
    } else {
      System.out.println("No se eliminó nada.");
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

  // ======================= AYUDAS DE PANTALLA =======================

  private void mostrarCategorias(Categoria[] categorias) {
    Map<Categoria, Integer> cuentas = servicio.contarPorCategoria();
    for (int i = 0; i < categorias.length; i++) {
      System.out.println((i + 1) + ". " + categorias[i] + " (" + cuentas.get(categorias[i]) + ")");
    }
  }

  // Pide elegir una categoría de la lista. Devuelve null si elige 0 (volver).
  private Categoria elegirCategoria() {
    Categoria[] categorias = Categoria.values();
    mostrarCategorias(categorias);
    System.out.println("0. Volver");

    int eleccion = leerEntero("Categoría: ");
    if (eleccion == 0) {
      return null;
    }
    if (eleccion < 1 || eleccion > categorias.length) {
      throw new IllegalArgumentException("Esa categoría no existe");
    }
    return categorias[eleccion - 1];
  }

  // Muestra de a ITEMS_POR_PAGINA para que no se llene la pantalla con cientos de líneas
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
