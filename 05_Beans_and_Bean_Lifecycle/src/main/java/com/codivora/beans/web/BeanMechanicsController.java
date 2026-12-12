package com.codivora.beans.web;

import com.codivora.beans.assembly.Gearbox;
import com.codivora.beans.assembly.SerialNumber;
import com.codivora.beans.factory.PaymentClient;
import com.codivora.beans.scope.PrototypeCounter;
import com.codivora.beans.scope.SingletonCounter;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.context.ApplicationContext;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/beans")
public class BeanMechanicsController {

  private final ApplicationContext context;
  private final Gearbox gearbox;
  private final SerialNumber serialNumber;
  private final ObjectProvider<PrototypeCounter> prototypeProvider;

  public BeanMechanicsController(
      ApplicationContext context,
      Gearbox gearbox,
      SerialNumber serialNumber,
      ObjectProvider<PrototypeCounter> prototypeProvider) {
    this.context = context;
    this.gearbox = gearbox;
    this.serialNumber = serialNumber;
    this.prototypeProvider = prototypeProvider;
  }

  @GetMapping("/factory-bean")
  public Map<String, Object> factoryBean() {
    Object product = context.getBean("paymentClient");
    Object factory = context.getBean("&paymentClient");
    Map<String, Object> body = new LinkedHashMap<>();
    body.put("getBean_paymentClient", product.getClass().getSimpleName());
    body.put("getBean_ampersand", factory.getClass().getSimpleName());
    body.put("product", ((PaymentClient) product).describe());
    body.put("note", "getBean(name)=product, getBean('&name')=the FactoryBean itself");
    return body;
  }

  @GetMapping("/config-proxy")
  public Map<String, Object> configProxy() {
    boolean same = gearbox.serialNumber() == serialNumber;
    Map<String, Object> body = new LinkedHashMap<>();
    body.put("gearboxSerialInstance", gearbox.serialNumber().instanceNumber());
    body.put("containerSerialInstance", serialNumber.instanceNumber());
    body.put("sameSingleton", same);
    body.put(
        "note",
        "@Configuration(proxyBeanMethods=true): gearbox() calling serialNumber() returns the one singleton");
    return body;
  }

  @GetMapping("/scopes")
  public Map<String, Object> scopes() {
    long singletonA = context.getBean(SingletonCounter.class).instanceId();
    long singletonB = context.getBean(SingletonCounter.class).instanceId();
    long prototypeA = prototypeProvider.getObject().instanceId();
    long prototypeB = prototypeProvider.getObject().instanceId();
    Map<String, Object> body = new LinkedHashMap<>();
    body.put("singletonSameInstance", singletonA == singletonB);
    body.put("prototypeSameInstance", prototypeA == prototypeB);
    body.put(
        "note",
        "singleton: one shared instance; prototype: a fresh instance per lookup (and no @PreDestroy)");
    return body;
  }

  @GetMapping("/container")
  public Map<String, Object> container() {
    Map<String, Object> body = new LinkedHashMap<>();
    body.put("contextType", context.getClass().getSimpleName());
    body.put("beanDefinitionCount", context.getBeanDefinitionCount());
    body.put("note", "ApplicationContext = BeanFactory + eager singletons + events + config");
    return body;
  }
}
