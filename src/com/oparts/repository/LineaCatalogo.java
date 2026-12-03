package com.oparts.repository;

public class LineaCatalogo {
  private final int numero;
  private final String texto;
  private final String[] campos;

  public LineaCatalogo(int numero, String texto, String[] campos) {
    this.numero = numero; //numero de linea dentro del archivo
    this.texto = texto; //la linea entera, en String
    this.campos = campos;//transformada a array
  }

  public int getNumero() { return numero; }

  public String getTexto() { return texto; }

  public String[] getCampos() { return campos; }
}
