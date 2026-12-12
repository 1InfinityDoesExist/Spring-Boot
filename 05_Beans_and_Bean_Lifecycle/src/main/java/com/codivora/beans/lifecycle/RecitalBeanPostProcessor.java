package com.codivora.beans.lifecycle;

import org.springframework.beans.BeansException;
import org.springframework.beans.factory.config.BeanPostProcessor;

public class RecitalBeanPostProcessor implements BeanPostProcessor {

  @Override
  public Object postProcessBeforeInitialization(Object bean, String beanName)
      throws BeansException {
    if (bean instanceof RecitalBean) {
      LifecycleLog.record(
          "4 BPP before-init", "postProcessBeforeInitialization('" + beanName + "')");
    }
    return bean;
  }

  @Override
  public Object postProcessAfterInitialization(Object bean, String beanName) throws BeansException {
    if (bean instanceof RecitalBean) {
      LifecycleLog.record(
          "6 BPP after-init", "proxy moment: @Transactional/@Async/AOP would wrap it here");
    }
    return bean;
  }
}
