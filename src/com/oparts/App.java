package com.oparts;

import com.oparts.repository.ArchivoCatalogo;
import com.oparts.repository.ArchivoPersonajes;
import com.oparts.repository.CargaPersonajes;
import com.oparts.repository.CargadorCatalogo;
import com.oparts.repository.CatalogoRepository;
import com.oparts.repository.PersonajeRepository;
import com.oparts.repository.Rechazo;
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
  // Clave de administrador por defecto
  private static final String CLAVE_POR_DEFECTO = "admin";

  public static void main(String[] args) {
    Path archivoCatalogo = Path.of("catalogo.txt");
    Path archivoPersonajes = Path.of("personajes.txt");

    
    try (Scanner scanner = new Scanner(System.in)) {
      MenuPersonaje menuPersonaje = armarMenuPersonaje(archivoPersonajes, scanner);
      MenuCatalogo menuCatalogo = armarMenuCatalogo(archivoCatalogo, scanner);

      new MenuPrincipal(menuPersonaje, menuCatalogo, scanner).iniciar();
    }
  }

  private static MenuPersonaje armarMenuPersonaje(Path archivo, Scanner scanner) {
    try {
      ArchivoPersonajes almacen = new ArchivoPersonajes(archivo);
      CargaPersonajes carga = almacen.cargar();

      System.out.println(carga.getPersonajes().size() + " personajes cargados desde \"" + archivo + "\"");
      if (!carga.getRechazos().isEmpty()) {
        System.out.println("Aviso: " + carga.getRechazos().size()
            + " linea(s) con errores no se cargaron (se conservan en el archivo):");
        for (Rechazo r : carga.getRechazos()) {
          System.out.println("  Linea " + r.getNumeroLinea() + ": " + r.getMotivo());
        }
      }

      PersonajeRepository repo = new PersonajeRepository(almacen, carga.getPersonajes());
      PersonajeService servicio = new PersonajeService(repo);
      return new MenuPersonaje(servicio, scanner);
    } catch (IOException e) {
      System.out.println("Aviso: no se pudo leer \"" + archivo + "\" (" + e.getMessage() + "). "
          + "Los personajes no estaran disponibles para no pisar el archivo.");
      return null;
    }
  }

  // Devuelve null si el archivo no se puede leer: los personajes siguen funcionando
  private static MenuCatalogo armarMenuCatalogo(Path archivo, Scanner scanner) {
    String clave = CLAVE_POR_DEFECTO;
    try {
      ResultadoCarga resultado = new CargadorCatalogo().cargar(archivo);
      CatalogoRepository repositorio =
          new CatalogoRepository(resultado.getCargados(), new ArchivoCatalogo(archivo));
      CatalogoService servicio = new CatalogoService(repositorio);
      AccesoService acceso = new AccesoService(clave);
      List<String> informe = new InformeCarga().generar(resultado, repositorio);

      return new MenuCatalogo(servicio, acceso, informe, resultado.getRechazos().size(), scanner);
    } catch (IOException e) {
      System.out.println("Aviso: no se pudo leer el catalogo \"" + archivo + "\". "
          + "Revisa que exista y que estes ejecutando desde la carpeta que lo contiene. "
          + "Los personajes funcionan igual.");
      return null;
    }
  }
}
