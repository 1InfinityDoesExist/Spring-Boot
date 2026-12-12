package com.codivora.layers.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.codivora.layers.domain.InventoryItem;
import com.codivora.layers.domain.OrderEntity;
import com.codivora.layers.dto.CreateOrderRequest;
import com.codivora.layers.dto.OrderResponse;
import com.codivora.layers.repository.InventoryRepository;
import com.codivora.layers.repository.OrderRepository;
import java.math.BigDecimal;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.test.util.ReflectionTestUtils;

class OrderServiceImplTest {

  private OrderRepository orderRepository;
  private InventoryRepository inventoryRepository;
  private OrderService service;

  @BeforeEach
  void setUp() {
    orderRepository = Mockito.mock(OrderRepository.class);
    inventoryRepository = Mockito.mock(InventoryRepository.class);
    service = new OrderServiceImpl(orderRepository, inventoryRepository);
  }

  @Test
  void placeReservesStockAndSaves() {
    when(inventoryRepository.findById("WIDGET"))
        .thenReturn(Optional.of(new InventoryItem("WIDGET", 5)));
    when(orderRepository.save(any(OrderEntity.class)))
        .thenAnswer(
            invocation -> {
              OrderEntity entity = invocation.getArgument(0);
              ReflectionTestUtils.setField(entity, "id", 42L);
              return entity;
            });

    OrderResponse response =
        service.place(
            new CreateOrderRequest("REF-1", 7L, "WIDGET", "Widget", 2, new BigDecimal("50")));

    assertThat(response.id()).isEqualTo(42L);
    assertThat(response.item()).isEqualTo("Widget");
    verify(inventoryRepository).save(any(InventoryItem.class));
  }

  @Test
  void placeRejectsOverLimitAndNeverTouchesRepository() {
    assertThatThrownBy(
            () ->
                service.place(
                    new CreateOrderRequest(
                        "REF-2", 7L, "WIDGET", "Widget", 1, new BigDecimal("100001"))))
        .isInstanceOf(OrderLimitExceededException.class);
    verify(orderRepository, never()).save(any());
  }

  @Test
  void getMissingThrowsNotFound() {
    when(orderRepository.findById(99L)).thenReturn(Optional.empty());
    assertThatThrownBy(() -> service.get(99L)).isInstanceOf(OrderNotFoundException.class);
  }
}
