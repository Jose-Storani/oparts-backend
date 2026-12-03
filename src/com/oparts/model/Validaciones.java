package com.oparts.model;

final class Validaciones {
 private Validaciones() { } //nadie va a llamar a validaciones con new Validaciones

  static String textoNoVacio(String valor, String mensaje) {
    if (valor == null || valor.isBlank()) {
      throw new IllegalArgumentException(mensaje);
    }
    return valor.trim();
  }

  //metodo para que no permita poner en clase o demas, un numero y que lo tome como ok
    static String textoConLetras(String valor, String mensajeVacio, String mensajeSinLetras) {
    String limpio = textoNoVacio(valor, mensajeVacio);
    for (int i = 0; i < limpio.length(); i++) {
      if (Character.isLetter(limpio.charAt(i))) {
        return limpio;
      }
    }
    throw new IllegalArgumentException(mensajeSinLetras);
  }

  static String textoOpcional(String valor) {
    if (valor == null) {
      return "";
    }
    return valor.trim();
  }

  static void exigirId(int id) {
    if (id < 1) {
      throw new IllegalArgumentException("El id debe ser mayor a 0");
    }
  }
}
