package com.codivora.status.service;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Service;

@Service
public class JobService {

  private final Map<String, String> jobs = new ConcurrentHashMap<>();

  public String submit() {
    String jobId = UUID.randomUUID().toString().substring(0, 8);
    jobs.put(jobId, "QUEUED");
    return jobId;
  }

  public Optional<String> status(String jobId) {
    return Optional.ofNullable(jobs.get(jobId));
  }
}
