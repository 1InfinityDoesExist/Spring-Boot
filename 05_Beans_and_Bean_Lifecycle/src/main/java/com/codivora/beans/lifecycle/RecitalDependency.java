package com.codivora.beans.lifecycle;

public class RecitalDependency {

  public RecitalDependency() {
    LifecycleLog.record("dependency ctor", "constructor-injected dependency built first");
  }
}
