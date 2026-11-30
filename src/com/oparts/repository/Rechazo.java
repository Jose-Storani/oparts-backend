package com.oparts.repository;

public class Rechazo {
  private final int numeroLinea;
  private final String texto;
  private final String motivo;

  public Rechazo(int numeroLinea, String texto, String motivo) {
    this.numeroLinea = numeroLinea;
    this.texto = texto;
    this.motivo = motivo;
  }

  public int getNumeroLinea() { return numeroLinea; }

  public String getTexto() { return texto; }

  public String getMotivo() { return motivo; }
}
