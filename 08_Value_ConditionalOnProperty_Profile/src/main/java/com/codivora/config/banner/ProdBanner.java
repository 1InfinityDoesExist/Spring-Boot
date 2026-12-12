package com.codivora.config.banner;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("prod")
public class ProdBanner implements EnvironmentBanner {
  @Override
  public String text() {
    return "PROD banner - real clients and locked-down logging";
  }
}
