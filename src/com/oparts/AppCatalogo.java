package com.oparts;

import com.oparts.repository.ArchivoCatalogo;
import com.oparts.repository.CargadorCatalogo;
import com.oparts.repository.CatalogoRepository;
import com.oparts.repository.ResultadoCarga;
import com.oparts.service.AccesoService;
import com.oparts.service.CatalogoService;
import com.oparts.service.InformeCarga;
import com.oparts.ui.MenuCatalogo;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

// Punto de entrada del catálogo: arma las piezas y las conecta (repositorio -> servicio -> menú)
public class AppCatalogo {
  // Clave de administrador por defecto. Se puede cambiar sin tocar el código
  // definiendo la variable de entorno OPARTS_CLAVE_ADMIN.
  private static final String CLAVE_POR_DEFECTO = "admin";

  public static void main(String[] args) {
    Path archivo = Path.of(args.length > 0 ? args[0] : "catalogo.txt");
    String clave = System.getenv("OPARTS_CLAVE_ADMIN");
    if (clave == null || clave.isBlank()) {
      clave = CLAVE_POR_DEFECTO;
    }

    try {
      ResultadoCarga resultado = new CargadorCatalogo().cargar(archivo);
      CatalogoRepository repositorio =
          new CatalogoRepository(resultado.getCargados(), new ArchivoCatalogo(archivo));
      CatalogoService servicio = new CatalogoService(repositorio);
      AccesoService acceso = new AccesoService(clave);
      List<String> informe = new InformeCarga().generar(resultado, repositorio);

      new MenuCatalogo(servicio, acceso, informe, resultado.getRechazos().size()).ejecutar();
    } catch (IOException e) {
      System.out.println("No se pudo leer el archivo \"" + archivo
          + "\". Revisá que exista y que estés ejecutando desde la carpeta que lo contiene.");
    }
  }
}
