package com.codivora.di.graph;

import org.springframework.stereotype.Component;

@Component
public class FrameBean {
  public FrameBean(FoundationBean foundation, BuildOrderLog log) {
    log.record("FrameBean");
  }
}
