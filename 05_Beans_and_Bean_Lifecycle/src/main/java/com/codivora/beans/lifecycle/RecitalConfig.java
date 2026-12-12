package com.codivora.beans.lifecycle;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RecitalConfig {

  @Bean
  public static RecitalBeanFactoryPostProcessor recitalBeanFactoryPostProcessor() {
    return new RecitalBeanFactoryPostProcessor();
  }

  @Bean
  public static RecitalBeanPostProcessor recitalBeanPostProcessor() {
    return new RecitalBeanPostProcessor();
  }

  @Bean
  public RecitalDependency recitalDependency() {
    return new RecitalDependency();
  }

  @Bean
  public RecitalFieldDependency recitalFieldDependency() {
    return new RecitalFieldDependency();
  }

  @Bean(initMethod = "customInit", destroyMethod = "customDestroy")
  public RecitalBean recitalBean(RecitalDependency recitalDependency) {
    return new RecitalBean(recitalDependency);
  }
}
