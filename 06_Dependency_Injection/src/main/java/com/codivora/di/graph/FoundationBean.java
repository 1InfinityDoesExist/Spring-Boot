package com.codivora.di.graph;

import org.springframework.stereotype.Component;

@Component
public class FoundationBean {
  public FoundationBean(BuildOrderLog log) {
    log.record("FoundationBean");
  }
}
