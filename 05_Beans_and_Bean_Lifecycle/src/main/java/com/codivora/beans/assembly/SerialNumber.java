package com.codivora.beans.assembly;

import java.util.concurrent.atomic.AtomicInteger;

public class SerialNumber {

  private static final AtomicInteger created = new AtomicInteger();

  private final int instanceNumber;

  public SerialNumber() {
    this.instanceNumber = created.incrementAndGet();
  }

  public int instanceNumber() {
    return instanceNumber;
  }
}
