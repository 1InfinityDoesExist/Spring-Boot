package com.codivora.beans.lifecycle;

public class RecitalFieldDependency {

  public RecitalFieldDependency() {
    LifecycleLog.record("field-dep ctor", "field-injected dependency built");
  }
}
