package com.codivora.scopes.custom;

import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;

@Service
public class CustomScopeProbe {
  private final ObjectProvider<ThreadBoundContext> provider;

  public CustomScopeProbe(ObjectProvider<ThreadBoundContext> provider) {
    this.provider = provider;
  }

  public List<String> idsOnThread() {
    return runOnNewThread(() -> List.of(provider.getObject().id(), provider.getObject().id()));
  }

  private List<String> runOnNewThread(Callable<List<String>> work) {
    ExecutorService executor = Executors.newSingleThreadExecutor();
    try {
      return executor.submit(work).get();
    } catch (InterruptedException | ExecutionException e) {
      Thread.currentThread().interrupt();
      throw new IllegalStateException(e);
    } finally {
      executor.shutdown();
    }
  }
}
