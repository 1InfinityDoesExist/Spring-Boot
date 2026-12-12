package com.codivora.config.banner;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("!prod")
public class DevBanner implements EnvironmentBanner {
  @Override
  public String text() {
    return "DEV banner - fakes and verbose logging";
  }
}
