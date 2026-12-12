package com.codivora.status.controller;

import com.codivora.status.service.JobService;
import java.net.URI;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/reports")
public class JobController {

  private final JobService service;

  public JobController(JobService service) {
    this.service = service;
  }

  @PostMapping
  public ResponseEntity<Map<String, Object>> submit() {
    String jobId = service.submit();
    return ResponseEntity.accepted()
        .location(URI.create("/api/reports/" + jobId))
        .body(Map.of("jobId", jobId, "status", "QUEUED", "poll", "/api/reports/" + jobId));
  }

  @GetMapping("/{jobId}")
  public ResponseEntity<Map<String, Object>> status(@PathVariable String jobId) {
    return service
        .status(jobId)
        .map(status -> ResponseEntity.ok(Map.<String, Object>of("jobId", jobId, "status", status)))
        .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).build());
  }
}
