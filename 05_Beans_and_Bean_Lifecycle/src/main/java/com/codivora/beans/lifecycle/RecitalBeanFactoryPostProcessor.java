package com.codivora.beans.lifecycle;

import org.springframework.beans.BeansException;
import org.springframework.beans.factory.config.BeanFactoryPostProcessor;
import org.springframework.beans.factory.config.ConfigurableListableBeanFactory;

public class RecitalBeanFactoryPostProcessor implements BeanFactoryPostProcessor {

  @Override
  public void postProcessBeanFactory(ConfigurableListableBeanFactory beanFactory)
      throws BeansException {
    LifecycleLog.record(
        "0 BeanFactoryPostProcessor",
        "metadata phase: editing "
            + beanFactory.getBeanDefinitionCount()
            + " definitions BEFORE any instance");
  }
}
