package com.codivora.mvc.web;

import com.codivora.mvc.model.Category;
import com.codivora.mvc.model.Product;
import com.codivora.mvc.model.dto.PageResponse;
import com.codivora.mvc.model.dto.ProductRequest;
import com.codivora.mvc.model.dto.ProductResponse;
import com.codivora.mvc.service.ProductService;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/products")
public class ProductController {

  private final ProductService productService;

  public ProductController(ProductService productService) {
    this.productService = productService;
  }

  @GetMapping(
      value = "/{id}",
      produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
  public ProductResponse get(@PathVariable long id) {
    return ProductResponse.from(productService.get(id));
  }

  @GetMapping
  public PageResponse<ProductResponse> list(
      @RequestParam(defaultValue = "0") int page,
      @RequestParam(defaultValue = "10") int size,
      @RequestParam(required = false) Category category,
      @RequestHeader(value = "X-Tenant", defaultValue = "public") String tenant) {
    List<Product> all = productService.find(category);
    int from = Math.min(page * size, all.size());
    int to = Math.min(from + size, all.size());
    List<ProductResponse> content =
        all.subList(from, to).stream().map(ProductResponse::from).toList();
    return new PageResponse<>(page, size, all.size(), content);
  }

  @GetMapping(params = "q")
  public List<ProductResponse> search(@RequestParam String q) {
    return productService.find(null).stream()
        .filter(product -> product.name().toLowerCase().contains(q.toLowerCase()))
        .map(ProductResponse::from)
        .toList();
  }

  @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
  public ResponseEntity<ProductResponse> create(@Valid @RequestBody ProductRequest request) {
    Product created = productService.create(request);
    return ResponseEntity.created(URI.create("/api/products/" + created.id()))
        .body(ProductResponse.from(created));
  }

  @PostMapping(value = "/quick", consumes = MediaType.APPLICATION_JSON_VALUE)
  @ResponseStatus(HttpStatus.CREATED)
  public ProductResponse quickCreate(@Valid @RequestBody ProductRequest request) {
    return ProductResponse.from(productService.create(request));
  }

  @PutMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
  public ProductResponse replace(
      @PathVariable long id, @Valid @RequestBody ProductRequest request) {
    return ProductResponse.from(productService.replace(id, request));
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<Void> delete(@PathVariable long id) {
    productService.delete(id);
    return ResponseEntity.noContent().build();
  }

  @GetMapping(value = "/{id}/label", produces = MediaType.TEXT_PLAIN_VALUE)
  public String label(
      @PathVariable long id,
      @RequestHeader(value = "Accept-Language", defaultValue = "en") String language) {
    Product product = productService.get(id);
    return "[" + language + "] " + product.name() + " = " + product.price();
  }

  @GetMapping("/whoami")
  public Map<String, String> whoami(
      @RequestHeader(value = "X-Client", defaultValue = "unknown") String client,
      @CookieValue(value = "session", defaultValue = "none") String session) {
    return Map.of(
        "client", client,
        "session", session,
        "boundFrom", "X-Client header and session cookie");
  }
}
