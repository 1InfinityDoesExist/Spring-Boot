package com.codivora.cache.web;

import com.codivora.cache.service.SchemaService;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/schema")
public class SchemaController {

  private final SchemaService schemaService;

  public SchemaController(SchemaService schemaService) {
    this.schemaService = schemaService;
  }

  @GetMapping("/ddl-auto")
  public Map<String, Object> ddlAuto() {
    return schemaService.ddlAutoModes();
  }

  @GetMapping("/columns")
  public Map<String, Object> columns(@RequestParam(defaultValue = "plans") String table) {
    return schemaService.physicalColumns(table);
  }
}
