package com.codivora.beans.lifecycle;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.BeanClassLoaderAware;
import org.springframework.beans.factory.BeanFactory;
import org.springframework.beans.factory.BeanFactoryAware;
import org.springframework.beans.factory.BeanNameAware;
import org.springframework.beans.factory.DisposableBean;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;

public class RecitalBean
    implements BeanNameAware,
        BeanClassLoaderAware,
        BeanFactoryAware,
        ApplicationContextAware,
        InitializingBean,
        DisposableBean {

  private final RecitalDependency constructorDependency;

  @Autowired private RecitalFieldDependency fieldDependency;

  public RecitalBean(RecitalDependency constructorDependency) {
    this.constructorDependency = constructorDependency;
    LifecycleLog.record(
        "1 INSTANTIATE",
        "constructor: ctor-dep=SET, field-dep=" + (fieldDependency == null ? "NULL" : "set"));
  }

  @Override
  public void setBeanName(String name) {
    LifecycleLog.record("3a BeanNameAware", "name=" + name);
  }

  @Override
  public void setBeanClassLoader(ClassLoader classLoader) {
    LifecycleLog.record("3b BeanClassLoaderAware", "classloader handed in");
  }

  @Override
  public void setBeanFactory(BeanFactory beanFactory) throws BeansException {
    LifecycleLog.record("3c BeanFactoryAware", "bean factory handed in");
  }

  @Override
  public void setApplicationContext(ApplicationContext applicationContext) {
    LifecycleLog.record("3d ApplicationContextAware", "context handed in");
  }

  @PostConstruct
  public void postConstruct() {
    LifecycleLog.record(
        "5a @PostConstruct",
        "field-dep now " + (fieldDependency == null ? "NULL" : "INJECTED - safe to use"));
  }

  @Override
  public void afterPropertiesSet() {
    LifecycleLog.record("5b afterPropertiesSet", "InitializingBean");
  }

  public void customInit() {
    LifecycleLog.record("5c init-method", "custom @Bean(initMethod)");
  }

  @PreDestroy
  public void preDestroy() {
    LifecycleLog.record("8a @PreDestroy", "annotation runs first on shutdown");
  }

  @Override
  public void destroy() {
    LifecycleLog.record("8b destroy()", "DisposableBean");
  }

  public void customDestroy() {
    LifecycleLog.record("8c destroy-method", "custom @Bean(destroyMethod)");
  }
}
