package com.codivora.rings.interceptor;

import com.codivora.rings.annotation.RequiresRole;
import com.codivora.rings.trace.TraceRecorder;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;

@Component
public class RingInterceptor implements HandlerInterceptor {

  private final TraceRecorder trace;

  public RingInterceptor(TraceRecorder trace) {
    this.trace = trace;
  }

  @Override
  public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
      throws IOException {
    trace.record("INTERCEPTOR preHandle (MVC ring, handler is now known)");
    if (handler instanceof HandlerMethod handlerMethod) {
      RequiresRole requiresRole = handlerMethod.getMethodAnnotation(RequiresRole.class);
      if (requiresRole != null && !requiresRole.value().equals(request.getHeader("X-Role"))) {
        trace.record("INTERCEPTOR preHandle -> 403 (need role " + requiresRole.value() + ")");
        response.sendError(403, "requires role " + requiresRole.value());
        return false;
      }
    }
    return true;
  }

  @Override
  public void postHandle(
      HttpServletRequest request,
      HttpServletResponse response,
      Object handler,
      ModelAndView modelAndView) {
    trace.record("INTERCEPTOR postHandle (REST body already serialized by converters)");
  }

  @Override
  public void afterCompletion(
      HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
    trace.record("INTERCEPTOR afterCompletion (always runs, ex=" + ex + ")");
  }
}
