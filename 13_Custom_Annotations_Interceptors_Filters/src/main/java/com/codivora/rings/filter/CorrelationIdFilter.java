package com.codivora.rings.filter;

import com.codivora.rings.trace.TraceRecorder;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.UUID;
import org.slf4j.MDC;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
@Order(1)
public class CorrelationIdFilter extends OncePerRequestFilter {

  private final TraceRecorder trace;

  public CorrelationIdFilter(TraceRecorder trace) {
    this.trace = trace;
  }

  @Override
  protected void doFilterInternal(
      HttpServletRequest request, HttpServletResponse response, FilterChain chain)
      throws ServletException, IOException {
    boolean tracked = !request.getRequestURI().startsWith("/trace");
    String correlationId =
        request.getHeader("X-Correlation-Id") != null
            ? request.getHeader("X-Correlation-Id")
            : UUID.randomUUID().toString().substring(0, 8);
    request.setAttribute("cid", correlationId);
    response.setHeader("X-Correlation-Id", correlationId);
    MDC.put("cid", correlationId);
    if (tracked) {
      trace.start();
      trace.record("FILTER[correlation] enter (servlet ring, @Order 1, outermost)");
    }
    try {
      chain.doFilter(request, response);
    } finally {
      if (tracked) {
        trace.record("FILTER[correlation] exit");
        trace.complete();
      }
      MDC.remove("cid");
    }
  }
}
