package com.codivora.intro.web;

import com.codivora.intro.model.Price;
import com.codivora.intro.model.dto.PriceRequest;
import com.codivora.intro.model.dto.PriceResponse;
import com.codivora.intro.service.PriceService;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/prices")
public class PriceController {

  private final PriceService priceService;

  public PriceController(PriceService priceService) {
    this.priceService = priceService;
  }

  @GetMapping
  public List<PriceResponse> all() {
    return priceService.findAll().stream().map(PriceResponse::from).toList();
  }

  @GetMapping("/{sku}")
  public PriceResponse quote(@PathVariable String sku) {
    return PriceResponse.from(priceService.quote(sku));
  }

  @PostMapping
  public ResponseEntity<PriceResponse> create(@Valid @RequestBody PriceRequest request) {
    Price created = priceService.create(request);
    return ResponseEntity.created(URI.create("/prices/" + created.sku()))
        .body(PriceResponse.from(created));
  }
}
