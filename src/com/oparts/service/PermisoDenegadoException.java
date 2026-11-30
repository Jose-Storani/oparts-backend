package com.oparts.service;

// Se lanza cuando alguien intenta hacer algo que su rol no permite
public class PermisoDenegadoException extends RuntimeException {
  public PermisoDenegadoException(String mensaje) {
    super(mensaje);
  }
}
