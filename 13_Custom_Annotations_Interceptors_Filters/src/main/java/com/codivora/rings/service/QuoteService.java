package com.codivora.rings.service;

import com.codivora.rings.annotation.RateLimited;
import org.springframework.stereotype.Service;

@Service
public class QuoteService {

  @RateLimited(perMinute = 5)
  public String quote(String user) {
    return "quote for " + user + ": 42.00";
  }
}
