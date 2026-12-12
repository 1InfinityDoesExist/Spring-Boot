package com.codivora.aop.web;

import com.codivora.aop.service.AccountService;
import com.codivora.aop.trace.AspectTrace;
import java.util.List;
import org.springframework.aop.support.AopUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/aop")
public class AopController {
  private final AccountService accounts;
  private final AspectTrace trace;

  public AopController(AccountService accounts, AspectTrace trace) {
    this.accounts = accounts;
    this.trace = trace;
  }

  @GetMapping("/timed")
  public CallReport timed() {
    trace.clear();
    String result = accounts.transfer(100);
    return new CallReport(
        result, "external call through the proxy -> @Timed applied", trace.snapshot());
  }

  @GetMapping("/self")
  public CallReport selfInvocation() {
    trace.clear();
    String result = accounts.selfInvokeTransfer(100);
    return new CallReport(
        result,
        "this.transfer() bypasses the proxy -> no @Timed entry in the trace",
        trace.snapshot());
  }

  @GetMapping("/self-fixed")
  public CallReport selfInvocationFixed() {
    trace.clear();
    String result = accounts.selfInvokeViaProxy(100);
    return new CallReport(
        result,
        "self-injected proxy re-enters the boundary -> inner transfer IS @Timed",
        trace.snapshot());
  }

  @GetMapping("/final")
  public CallReport finalMethod() {
    trace.clear();
    String result = accounts.finalTransfer(100);
    return new CallReport(
        result,
        "final method cannot be overridden by CGLIB -> advice silently skipped (empty trace)",
        trace.snapshot());
  }

  @GetMapping("/retry")
  public CallReport retry() {
    trace.clear();
    accounts.resetFlaky();
    String result = accounts.flakyCharge();
    return new CallReport(
        result, "@Around retry aspect re-invokes proceed() until success", trace.snapshot());
  }

  @GetMapping("/order")
  public CallReport ordering() {
    trace.clear();
    String result = accounts.adminAction();
    return new CallReport(
        result,
        "@Order: Security(1) is the outer ring, Timing(2) inner, Logging(3) innermost",
        trace.snapshot());
  }

  @GetMapping("/throwing")
  public CallReport throwing() {
    trace.clear();
    String caught;
    try {
      accounts.risky();
      caught = "no exception";
    } catch (RuntimeException e) {
      caught = e.getClass().getSimpleName() + ": " + e.getMessage();
    }
    return new CallReport(caught, "@AfterThrowing observed the exception", trace.snapshot());
  }

  @GetMapping("/proxy")
  public ProxyReport proxy() {
    return new ProxyReport(
        accounts.getClass().getName(),
        AopUtils.isAopProxy(accounts),
        AopUtils.isCglibProxy(accounts));
  }

  public record CallReport(String result, String note, List<String> trace) {}

  public record ProxyReport(String runtimeClass, boolean isAopProxy, boolean isCglibProxy) {}
}
