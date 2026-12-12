package com.codivora.beans.assembly;

public class Gearbox {

  private final SerialNumber serialNumber;

  public Gearbox(SerialNumber serialNumber) {
    this.serialNumber = serialNumber;
  }

  public SerialNumber serialNumber() {
    return serialNumber;
  }
}
