package com.oparts.model;

public enum Categoria {
  CYBERPUNK, STEAMPUNK, OPART, ARMA, MAGICO, BASICO, VEHICULO, KUNDUM, KUNDUM_ITEM;

  public static Categoria desdeTexto(String texto) {
    if (texto == null || texto.isBlank()) {
      throw new IllegalArgumentException("La categoria no puede estar vacia");
    }
    try {
      return Categoria.valueOf(texto.trim().toUpperCase());
    } catch (IllegalArgumentException e) {
      throw new IllegalArgumentException("Categoria invalida: \"" + texto.trim() + "\"");
    }
  }
}
