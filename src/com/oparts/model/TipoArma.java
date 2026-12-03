package com.oparts.model;

public enum TipoArma {
  T1, T2, T3;

  public static TipoArma desdeTexto(String texto) {
    String limpio = Validaciones.textoNoVacio(texto, "El tipo de arma no puede estar vacio");
    try {
      return TipoArma.valueOf(limpio.toUpperCase());
    } catch (IllegalArgumentException e) {
      throw new IllegalArgumentException(
          "Tipo de arma inválido: \"" + limpio + "\". Valores válidos: T1, T2, T3");
    }
  }
}
