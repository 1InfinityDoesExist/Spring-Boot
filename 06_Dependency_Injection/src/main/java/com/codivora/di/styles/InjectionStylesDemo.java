package com.codivora.di.styles;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class InjectionStylesDemo {
  private final Notifier constructorNotifier;

  @Autowired private Notifier fieldNotifier;

  private AuditSink optionalSetterSink;

  public InjectionStylesDemo(Notifier constructorNotifier) {
    this.constructorNotifier = constructorNotifier;
  }

  @Autowired(required = false)
  public void setOptionalSink(AuditSink optionalSetterSink) {
    this.optionalSetterSink = optionalSetterSink;
  }

  public boolean constructorInjected() {
    return constructorNotifier != null;
  }

  public boolean fieldInjected() {
    return fieldNotifier != null;
  }

  public boolean optionalPresent() {
    return optionalSetterSink != null;
  }

  public String demonstrate() {
    return constructorNotifier.send("wired via constructor (final, immutable)");
  }
}
