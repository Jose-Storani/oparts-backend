package com.oparts;

import com.oparts.repository.ArchivoCatalogo;
import com.oparts.repository.CargadorCatalogo;
import com.oparts.repository.CatalogoRepository;
import com.oparts.repository.PersonajeRepository;
import com.oparts.repository.ResultadoCarga;
import com.oparts.service.AccesoService;
import com.oparts.service.CatalogoService;
import com.oparts.service.InformeCarga;
import com.oparts.service.PersonajeService;
import com.oparts.ui.MenuCatalogo;
import com.oparts.ui.MenuPersonaje;
import com.oparts.ui.MenuPrincipal;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Scanner;

public class App {
  // Clave de administrador por defecto. Deberia ser una variable de entorno,
  private static final String CLAVE_POR_DEFECTO = "admin";

  public static void main(String[] args) {
    Path archivoCatalogo = Path.of("catalogo.txt");


    try (Scanner scanner = new Scanner(System.in)) {
      MenuPersonaje menuPersonaje = armarMenuPersonaje(scanner);
      MenuCatalogo menuCatalogo = armarMenuCatalogo(archivoCatalogo, scanner);

      new MenuPrincipal(menuPersonaje, menuCatalogo, scanner).iniciar();
    }
  }

  //crea repo, crea serv del pj
  private static MenuPersonaje armarMenuPersonaje(Scanner scanner) {
    PersonajeRepository repo = new PersonajeRepository();
    PersonajeService servicio = new PersonajeService(repo);
    return new MenuPersonaje(servicio, scanner);
  }

  
  private static MenuCatalogo armarMenuCatalogo(Path archivo, Scanner scanner) {
   

    try {
      ResultadoCarga resultado = new CargadorCatalogo().cargar(archivo);
      CatalogoRepository repositorio =
          new CatalogoRepository(resultado.getCargados(), new ArchivoCatalogo(archivo));
      CatalogoService servicio = new CatalogoService(repositorio);
      AccesoService acceso = new AccesoService(CLAVE_POR_DEFECTO);
      List<String> informe = new InformeCarga().generar(resultado, repositorio);

      return new MenuCatalogo(servicio, acceso, informe, resultado.getRechazos().size(), scanner);
    } catch (IOException e) {
      System.out.println("No se pudo leer el catálogo \"" + archivo + "\"");
      return null;
    }
  }
}
