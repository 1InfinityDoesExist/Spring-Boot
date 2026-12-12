package com.codivora.rings.filter;

import com.codivora.rings.trace.TraceRecorder;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.ContentCachingResponseWrapper;

@Component
@Order(2)
public class TimingFilter extends OncePerRequestFilter {

  private final TraceRecorder trace;

  public TimingFilter(TraceRecorder trace) {
    this.trace = trace;
  }

  @Override
  protected void doFilterInternal(
      HttpServletRequest request, HttpServletResponse response, FilterChain chain)
      throws ServletException, IOException {
    long startNanos = System.nanoTime();
    ContentCachingResponseWrapper buffered = new ContentCachingResponseWrapper(response);
    trace.record("FILTER[timing] enter (servlet ring, @Order 2, inner of correlation)");
    try {
      chain.doFilter(request, buffered);
    } finally {
      long millis = (System.nanoTime() - startNanos) / 1_000_000;
      buffered.setHeader("X-Elapsed-Ms", String.valueOf(millis));
      trace.record("FILTER[timing] exit");
      buffered.copyBodyToResponse();
    }
  }
}
