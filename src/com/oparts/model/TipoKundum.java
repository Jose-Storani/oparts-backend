package com.oparts.model;

public enum TipoKundum {
  BRONCE("Bronce"),
  PLATA("Plata"),
  ORO("Oro"),
  ANTIGUA("Antigua");

  private final String etiqueta;

  TipoKundum(String etiqueta) {
    this.etiqueta = etiqueta;
  }

  public String getEtiqueta() {
    return etiqueta;
  }

  public static TipoKundum desdeTexto(String texto) {
    String limpio = Validaciones.textoNoVacio(texto, "El tipo de Kundum no puede estar vacio");
    try {
      return TipoKundum.valueOf(limpio.toUpperCase());
    } catch (IllegalArgumentException e) {
      throw new IllegalArgumentException(
          "Tipo de Kundum invalido: \"" + limpio + "\". Valores validos: Bronce, Plata, Oro, Antigua");
    }
  }
}
