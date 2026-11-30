package com.oparts.repository;

// Se lanza cuando no se pudo escribir en el archivo del catálogo.
// Es "unchecked" (RuntimeException) para no obligar a declarar throws en cada capa.
public class ErrorDeGuardado extends RuntimeException {
  public ErrorDeGuardado(String mensaje) {
    super(mensaje);
  }

  public ErrorDeGuardado(String mensaje, Throwable causa) {
    super(mensaje, causa);
  }
}
