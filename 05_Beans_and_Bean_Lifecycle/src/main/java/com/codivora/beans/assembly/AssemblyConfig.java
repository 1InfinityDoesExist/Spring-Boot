package com.codivora.beans.assembly;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = true)
public class AssemblyConfig {

  @Bean
  public SerialNumber serialNumber() {
    return new SerialNumber();
  }

  @Bean
  public Gearbox gearbox() {
    return new Gearbox(serialNumber());
  }
}
