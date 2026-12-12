package com.codivora.mvc.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class RequestTimingInterceptor implements HandlerInterceptor {

  private static final Logger log = LoggerFactory.getLogger(RequestTimingInterceptor.class);
  private static final String START = "startNanos";

  @Override
  public boolean preHandle(
      HttpServletRequest request, HttpServletResponse response, Object handler) {
    request.setAttribute(START, System.nanoTime());
    log.info("interceptor preHandle: {} {}", request.getMethod(), request.getRequestURI());
    return true;
  }

  @Override
  public void afterCompletion(
      HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
    Object start = request.getAttribute(START);
    if (start instanceof Long startNanos) {
      long micros = (System.nanoTime() - startNanos) / 1000;
      log.info(
          "interceptor afterCompletion: {} {} -> {} ({} us)",
          request.getMethod(),
          request.getRequestURI(),
          response.getStatus(),
          micros);
    }
  }
}
