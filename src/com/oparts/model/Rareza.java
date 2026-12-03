package com.oparts.model;

public enum Rareza {
  E, D, C, B, A, S, SS, SSS;

  public static Rareza desdeTexto(String texto) {
    String limpio = Validaciones.textoNoVacio(texto, "La rareza no puede estar vacia");
    try {
      return Rareza.valueOf(limpio.toUpperCase());
    } catch (IllegalArgumentException e) {
      throw new IllegalArgumentException(
          "Rareza inválida: \"" + limpio + "\". Valores válidos: E, D, C, B, A, S, SS, SSS"); //este mensaje deberia contener un for que recorrar los enums , si el dia de manana modifico algo, tambien deberia hardcodear este mensaje
    }
  }
}
