package com.codivora.di.graph;

import org.springframework.stereotype.Component;

@Component
public class RoofBean {
  public RoofBean(FrameBean frame, BuildOrderLog log) {
    log.record("RoofBean");
  }
}
