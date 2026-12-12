package com.codivora.intro.service;

import com.codivora.intro.model.Price;
import com.codivora.intro.model.dto.PriceRequest;
import java.util.List;

public interface PriceService {

  Price quote(String sku);

  Price create(PriceRequest request);

  List<Price> findAll();
}
