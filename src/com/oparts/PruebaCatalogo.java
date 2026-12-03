package com.oparts;

import com.oparts.model.Categoria;
import com.oparts.model.ElementoCatalogo;
import com.oparts.repository.ArchivoCatalogo;
import com.oparts.repository.CargadorCatalogo;
import com.oparts.repository.CatalogoRepository;
import com.oparts.repository.ResultadoCarga;
import com.oparts.service.CatalogoService;
import com.oparts.service.InformeCarga;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

public class PruebaCatalogo {
  public static void main(String[] args) throws IOException {
    Path ruta = Path.of("catalogo.txt");
    // 1. Cargar el archivo (lo que ya teniamos)
    ResultadoCarga resultado = new CargadorCatalogo().cargar(ruta);

    // 2. Armar el repositorio con los items que si se pudieron cargar
    CatalogoRepository catalogo = new CatalogoRepository(resultado.getCargados(),new ArchivoCatalogo(ruta));

    // 3. Reporte de la carga
    System.out.println("=== REPORTE DE CARGA ===");
    for (String linea : new InformeCarga().generar(resultado, catalogo)) {
      System.out.println(linea);
    }

    // 4. Consultas
    System.out.println("\n=== ARMAS (primeras 3) ===");
    List<ElementoCatalogo> armas = catalogo.listarPorCategoria(Categoria.ARMA);
    for (int i = 0; i < 3 && i < armas.size(); i++) {
      System.out.println(armas.get(i));
    }

    System.out.println("\n=== BUSCAR \"kundum\" ===");
    mostrarLista(catalogo.buscarPorNombre("kundum"));

    System.out.println("\n=== BUSCAR \"KUNDUM\" (mayusculas) ===");
    System.out.println("Resultados: " + catalogo.buscarPorNombre("KUNDUM").size());

    System.out.println("\n=== BUSCAR \"\" (vacio) ===");
    System.out.println("Resultados: " + catalogo.buscarPorNombre("  ").size());

    System.out.println("\n=== DETALLE POR ID ===");
    CatalogoService servicio = new CatalogoService(catalogo);
    mostrarDetalle(servicio, 1);
    mostrarDetalle(servicio, 9999);
  }

  private static void mostrarLista(List<ElementoCatalogo> lista) {
    for (ElementoCatalogo e : lista) {
      System.out.println(e);
    }
  }

  // Hace lo mismo que hara la UI: llamar al servicio y atrapar el error para mostrar el mensaje
  private static void mostrarDetalle(CatalogoService servicio, int id) {
    try {
      System.out.println("Encontrado: " + servicio.obtenerItem(id));
    } catch (IllegalArgumentException e) {
      System.out.println("Aviso: " + e.getMessage());
    }
  }
}
