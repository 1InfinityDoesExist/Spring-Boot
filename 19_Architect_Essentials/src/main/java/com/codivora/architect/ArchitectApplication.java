package com.codivora.architect;

import com.codivora.architect.config.ShopProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableCaching
@EnableScheduling
@EnableConfigurationProperties(ShopProperties.class)
public class ArchitectApplication {
  public static void main(String[] args) {
    SpringApplication.run(ArchitectApplication.class, args);
  }
}
