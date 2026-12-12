package com.codivora.jdbc.exception;

public class EmailTakenException extends RuntimeException {
  public EmailTakenException(String email) {
    super("email already registered: " + email);
  }
}
