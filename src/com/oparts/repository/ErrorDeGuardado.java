package com.oparts.repository;


public class ErrorDeGuardado extends RuntimeException {
  public ErrorDeGuardado(String mensaje) {
    super(mensaje);
  }

  public ErrorDeGuardado(String mensaje, Throwable causa) {
    super(mensaje, causa);
  }
}
