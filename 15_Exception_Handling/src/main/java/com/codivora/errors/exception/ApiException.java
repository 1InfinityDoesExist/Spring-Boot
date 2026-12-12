package com.codivora.errors.exception;

import org.springframework.http.HttpStatus;

public abstract class ApiException extends RuntimeException {

  private final HttpStatus status;
  private final String typeSlug;
  private final String title;

  protected ApiException(HttpStatus status, String typeSlug, String title, String detail) {
    super(detail);
    this.status = status;
    this.typeSlug = typeSlug;
    this.title = title;
  }

  public HttpStatus getStatus() {
    return status;
  }

  public String getTypeSlug() {
    return typeSlug;
  }

  public String getTitle() {
    return title;
  }
}
