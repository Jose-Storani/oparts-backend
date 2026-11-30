package com.oparts;

import com.oparts.model.Categoria;
import com.oparts.model.ElementoCatalogo;
import com.oparts.model.Rol;
import com.oparts.repository.ArchivoCatalogo;
import com.oparts.repository.CargadorCatalogo;
import com.oparts.repository.CatalogoRepository;
import com.oparts.repository.EsquemaCatalogo;
import com.oparts.repository.ErrorDeGuardado;
import com.oparts.repository.LineaCatalogo;
import com.oparts.repository.ConversorCatalogo;
import com.oparts.repository.Rechazo;
import com.oparts.repository.ResultadoCarga;
import com.oparts.service.AccesoService;
import com.oparts.service.CatalogoService;
import com.oparts.service.PermisoDenegadoException;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Arrays;
import java.util.List;

// Prueba el modo admin sobre una COPIA del catálogo (catalogo_prueba_admin.txt).
// El catalogo.txt real no se toca. Al final borra la copia.
public class PruebaAdmin {
  private static int fallos = 0;

  public static void main(String[] args) throws IOException {
    Path original = Path.of("catalogo.txt");
    Path copia = Path.of("catalogo_prueba_admin.txt");
    Path respaldo = Path.of("catalogo_prueba_admin.txt.bak");
    Files.copy(original, copia, StandardCopyOption.REPLACE_EXISTING);

    try {
      probar(copia);
    } finally {
      Files.deleteIfExists(copia);
      Files.deleteIfExists(respaldo);
    }

    System.out.println(fallos == 0 ? "\nTODO OK" : "\nHAY " + fallos + " FALLO(S)");
  }

  private static void probar(Path copia) throws IOException {
    ResultadoCarga carga = new CargadorCatalogo().cargar(copia);
    CatalogoRepository repo = new CatalogoRepository(carga.getCargados(), new ArchivoCatalogo(copia));
    CatalogoService servicio = new CatalogoService(repo);
    int inicial = servicio.cantidad();
    int comentariosInicial = contarComentarios(copia);
    int rechazadosInicial = carga.getRechazos().size(); // las líneas con errores que ya trae el archivo

    System.out.println("1. Ida y vuelta de TODOS los items (objeto -> texto -> objeto)");
    int desiguales = 0;
    ConversorCatalogo conversor = new ConversorCatalogo();
    for (ElementoCatalogo e : carga.getCargados()) {
      String[] valores = EsquemaCatalogo.valoresDe(e);
      String linea = EsquemaCatalogo.armarLinea(e.getCategoria(), e.getId(), valores);
      ElementoCatalogo vuelta = conversor.convertir(new LineaCatalogo(0, linea, linea.split(";", -1)));
      if (!Arrays.equals(valores, EsquemaCatalogo.valoresDe(vuelta))) {
        desiguales++;
      }
    }
    comprobar(desiguales == 0, "los " + inicial + " items vuelven idénticos (diferentes: " + desiguales + ")");

    System.out.println("2. Agregar un item de cada categoría (como admin)");
    String[][] nuevos = {
        {"Test Cyber", "desc", "efecto", "B", "1000"},
        {"Test Steam", "", "efecto", "", "500"},
        {"Test OPart", "desc", "efecto", "A", "2000", "50", "", "S"},
        {"Test Arma", "T1", "5", "1d6", "10", "-2", "300"},
        {"Test Magico", "", "efecto", "700"},
        {"Test Basico", "desc", "50"},
        {"Test Vehiculo", "1000", "2000"},
        {"Bronce", "100"},
        {"Test KundumItem", "desc", "efecto"}
    };
    Categoria[] categorias = {Categoria.CYBERPUNK, Categoria.STEAMPUNK, Categoria.OPART,
        Categoria.ARMA, Categoria.MAGICO, Categoria.BASICO, Categoria.VEHICULO,
        Categoria.KUNDUM, Categoria.KUNDUM_ITEM};
    int idEsperado = repo.proximoId();
    boolean idsCorrectos = true;
    int primerIdNuevo = idEsperado;
    for (int i = 0; i < categorias.length; i++) {
      ElementoCatalogo creado = servicio.agregar(Rol.ADMIN, categorias[i], nuevos[i]);
      if (creado.getId() != idEsperado || creado.getCategoria() != categorias[i]) {
        idsCorrectos = false;
      }
      idEsperado++;
    }
    comprobar(idsCorrectos, "ids consecutivos desde " + primerIdNuevo);
    comprobar(servicio.cantidad() == inicial + 9, "en memoria hay " + servicio.cantidad() + " items");

    ResultadoCarga recarga = new CargadorCatalogo().cargar(copia);
    comprobar(recarga.getCargados().size() == inicial + 9, "recargando el archivo hay " + recarga.getCargados().size());
    comprobar(recarga.getRechazos().size() == rechazadosInicial,
        "siguen las " + rechazadosInicial + " líneas rechazadas (hay " + recarga.getRechazos().size() + ")");
    comprobar(contarComentarios(copia) == comentariosInicial, "los comentarios del archivo siguen intactos");
    String contenido = Files.readString(copia, StandardCharsets.UTF_8);
    boolean todasPresentes = true;
    for (Rechazo r : carga.getRechazos()) {
      if (!contenido.contains(r.getTexto())) {
        todasPresentes = false;
      }
    }
    comprobar(todasPresentes, "el texto de cada línea rechazada sigue en el archivo, sin tocar");

    System.out.println("3. Datos inválidos NO tocan el archivo");
    String antes = Files.readString(copia, StandardCharsets.UTF_8);
    comprobar(falla(() -> servicio.agregar(Rol.ADMIN, Categoria.ARMA, new String[] {"Mala", "T1", "5", "1d6", "0", "-2", "300"})), "arma con durabilidad 0 es rechazada");
    comprobar(falla(() -> servicio.agregar(Rol.ADMIN, Categoria.BASICO, new String[] {"Con;punto", "d", "5"})), "un ';' en un campo es rechazado");
    comprobar(falla(() -> servicio.agregar(Rol.ADMIN, Categoria.BASICO, new String[] {"Sin precio", "d", ""})), "precio vacío es rechazado");
    comprobar(falla(() -> servicio.agregar(Rol.ADMIN, Categoria.ARMA, new String[] {"Pocos", "T1"})), "cantidad de datos incorrecta es rechazada");
    comprobar(antes.equals(Files.readString(copia, StandardCharsets.UTF_8)), "el archivo quedó idéntico");
    comprobar(servicio.cantidad() == inicial + 9, "la memoria quedó igual");

    System.out.println("4. Editar");
    String[] valores = servicio.valoresActuales(Rol.ADMIN, 1);
    valores[0] = "Analizador EDITADO";
    ElementoCatalogo editado = servicio.editar(Rol.ADMIN, 1, valores);
    comprobar(editado.getNombre().equals("Analizador EDITADO") && editado.getId() == 1, "el item 1 cambió de nombre y conserva su id");
    comprobar(servicio.listarTodos().get(0).getId() == 1, "conserva su posición en el listado");
    comprobar(new CargadorCatalogo().cargar(copia).getCargados().get(0).getNombre().equals("Analizador EDITADO"), "el cambio está en el archivo");
    comprobar(falla(() -> servicio.editar(Rol.ADMIN, 1, new String[] {"", "d", "e", "B", "10"})), "editar con nombre vacío es rechazado");
    comprobar(servicio.obtenerItem(1).getNombre().equals("Analizador EDITADO"), "tras el error el item sigue como estaba");

    System.out.println("5. Eliminar");
    servicio.eliminar(Rol.ADMIN, primerIdNuevo);
    comprobar(servicio.cantidad() == inicial + 8, "en memoria hay " + servicio.cantidad());
    ResultadoCarga trasEliminar = new CargadorCatalogo().cargar(copia);
    comprobar(trasEliminar.getCargados().size() == inicial + 8, "en el archivo también");
    comprobar(trasEliminar.getRechazos().size() == rechazadosInicial, "siguen las " + rechazadosInicial + " rechazadas");
    comprobar(falla(() -> servicio.eliminar(Rol.ADMIN, 99999)), "eliminar un id inexistente da error");
    int idSiguiente = repo.proximoId();
    comprobar(idSiguiente == primerIdNuevo + 9, "el id " + primerIdNuevo + " no se reutiliza mientras haya mayores (próximo: " + idSiguiente + ")");

    System.out.println("6. Permisos");
    String antesPermisos = Files.readString(copia, StandardCharsets.UTF_8);
    comprobar(lanza(PermisoDenegadoException.class, () -> servicio.agregar(Rol.JUGADOR, Categoria.BASICO, new String[] {"X", "d", "5"})), "un jugador no puede agregar");
    comprobar(lanza(PermisoDenegadoException.class, () -> servicio.editar(Rol.JUGADOR, 1, valores)), "un jugador no puede editar");
    comprobar(lanza(PermisoDenegadoException.class, () -> servicio.eliminar(Rol.JUGADOR, 1)), "un jugador no puede eliminar");
    comprobar(antesPermisos.equals(Files.readString(copia, StandardCharsets.UTF_8)), "el archivo no cambió");
    AccesoService acceso = new AccesoService("secreta");
    comprobar(acceso.iniciarSesionAdmin("secreta") == Rol.ADMIN, "la clave correcta da rol ADMIN");
    comprobar(lanza(PermisoDenegadoException.class, () -> acceso.iniciarSesionAdmin("otra")), "una clave incorrecta es rechazada");

    System.out.println("7. Catálogo de solo lectura");
    CatalogoRepository soloLectura = new CatalogoRepository(carga.getCargados());
    comprobar(lanza(ErrorDeGuardado.class, () -> soloLectura.eliminar(1)), "sin archivo asociado no se puede modificar");

    System.out.println("8. Copia de seguridad");
    comprobar(Files.exists(Path.of("catalogo_prueba_admin.txt.bak")), "se creó el archivo .bak antes del primer cambio");
  }

  // ----- ayudas para la prueba -----

  private static void comprobar(boolean condicion, String descripcion) {
    System.out.println("   " + (condicion ? "OK     " : "FALLO  ") + descripcion);
    if (!condicion) {
      fallos++;
    }
  }

  private static boolean falla(Runnable accion) {
    return lanza(RuntimeException.class, accion);
  }

  private static boolean lanza(Class<? extends RuntimeException> tipo, Runnable accion) {
    try {
      accion.run();
      return false;
    } catch (RuntimeException e) {
      return tipo.isInstance(e);
    }
  }

  private static int contarComentarios(Path archivo) throws IOException {
    int cantidad = 0;
    List<String> lineas = Files.readAllLines(archivo, StandardCharsets.UTF_8);
    for (String linea : lineas) {
      if (linea.startsWith("#")) {
        cantidad++;
      }
    }
    return cantidad;
  }
}
