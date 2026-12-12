package com.codivora.rings.service;

import com.codivora.rings.annotation.Audited;
import com.codivora.rings.trace.TraceRecorder;
import org.springframework.stereotype.Service;

@Service
public class OnionService {

  private final TraceRecorder trace;

  public OnionService(TraceRecorder trace) {
    this.trace = trace;
  }

  @Audited("onion")
  public String execute() {
    trace.record("METHOD body (OnionService.execute — the innermost work)");
    return "handled";
  }
}
