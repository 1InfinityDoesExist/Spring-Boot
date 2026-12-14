package com.codivora.di.cycle;

import java.util.Objects;
import java.util.stream.Stream;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;

@Component
public class CircularDependencyProbe {

  public String constructorCycleOutcome() {
    try (AnnotationConfigApplicationContext ctx = new AnnotationConfigApplicationContext()) {
      ctx.register(ConstructorA.class, ConstructorB.class);
      ctx.refresh();
      return "unexpected: constructor cycle booted";
    } catch (Exception e) {
      return "FAILED FAST at startup -> " + rootType(e);
    }
  }

  public String fieldCycleOutcome() {
    try (AnnotationConfigApplicationContext ctx = new AnnotationConfigApplicationContext()) {
      ctx.register(FieldA.class, FieldB.class);
      ctx.refresh();
      FieldA a = ctx.getBean(FieldA.class);
      FieldB b = ctx.getBean(FieldB.class);
      boolean wired = a.b != null && b.a != null && a.b.a == a;
      return "RESOLVED via 3-level cache -> mutual references wired=" + wired;
    } catch (Exception e) {
      return "unexpected failure -> " + rootType(e);
    }
  }

  public String lazyCycleOutcome() {
    try (AnnotationConfigApplicationContext ctx = new AnnotationConfigApplicationContext()) {
      ctx.register(LazyA.class, LazyB.class);
      ctx.refresh();
      LazyA a = ctx.getBean(LazyA.class);
      return "RESOLVED via @Lazy proxy -> first call reaches real B: " + a.callB();
    } catch (Exception e) {
      return "unexpected failure -> " + rootType(e);
    }
  }

  private static String rootType(Throwable error) {
    return Stream.iterate(error, Throwable::getCause)
        .takeWhile(Objects::nonNull)
        .reduce((outer, inner) -> inner)
        .orElse(error)
        .getClass()
        .getSimpleName();
  }

  static class ConstructorA {
    ConstructorA(ConstructorB b) {}
  }

  static class ConstructorB {
    ConstructorB(ConstructorA a) {}
  }

  static class FieldA {
    @Autowired FieldB b;
  }

  static class FieldB {
    @Autowired FieldA a;
  }

  static class LazyA {
    private final LazyB b;

    LazyA(@Lazy LazyB b) {
      this.b = b;
    }

    String callB() {
      return b.name();
    }
  }

  static class LazyB {
    private final LazyA a;

    LazyB(LazyA a) {
      this.a = a;
    }

    String name() {
      return "real-LazyB";
    }
  }
}
