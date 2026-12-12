package com.codivora.scopes.session;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;
import org.springframework.context.annotation.Scope;
import org.springframework.context.annotation.ScopedProxyMode;
import org.springframework.stereotype.Component;
import org.springframework.web.context.WebApplicationContext;

@Component
@Scope(value = WebApplicationContext.SCOPE_SESSION, proxyMode = ScopedProxyMode.TARGET_CLASS)
public class SessionCart {
  private final String cartId = UUID.randomUUID().toString().substring(0, 8);
  private final List<String> items = new CopyOnWriteArrayList<>();

  public void add(String item) {
    items.add(item);
  }

  public String cartId() {
    return cartId;
  }

  public List<String> items() {
    return List.copyOf(items);
  }
}
