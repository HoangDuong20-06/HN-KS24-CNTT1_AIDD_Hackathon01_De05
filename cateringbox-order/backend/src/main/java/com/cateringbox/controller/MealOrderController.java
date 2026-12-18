package com.cateringbox.controller;

import com.cateringbox.dto.ChangeQuantityRequest;
import com.cateringbox.dto.ChangeQuantityResponse;
import com.cateringbox.dto.CreateOrderRequest;
import com.cateringbox.dto.DeliverOrderRequest;
import com.cateringbox.model.MealOrder;
import com.cateringbox.model.QuantityChangeLog;
import com.cateringbox.service.MealOrderService;
import com.fasterxml.jackson.databind.JsonNode;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/orders")
public class MealOrderController {
  private final MealOrderService mealOrderService;

  public MealOrderController(MealOrderService mealOrderService) {
    this.mealOrderService = mealOrderService;
  }

  @GetMapping
  public Map<String, List<MealOrder>> listOrders(
      @RequestParam(required = false) String status,
      @RequestParam(required = false) String date) {
    return Map.of("orders", mealOrderService.listOrders(status, date));
  }

  @PostMapping
  public ResponseEntity<Map<String, MealOrder>> createOrder(@RequestBody CreateOrderRequest request) {
    MealOrder created = mealOrderService.createOrder(request);
    return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("order", created));
  }

  @PostMapping("/{id}/confirm")
  public Map<String, MealOrder> confirmOrder(@PathVariable Long id) {
    return Map.of("order", mealOrderService.confirmOrder(id));
  }

  @PostMapping("/{id}/deliver")
  public Map<String, MealOrder> deliverOrder(
      @PathVariable Long id, @RequestBody(required = false) JsonNode body) {
    DeliverOrderRequest request = DeliverOrderRequest.fromBody(body);
    return Map.of("order", mealOrderService.deliverOrder(id, request.lateMinutes()));
  }

  @PostMapping("/{id}/quantity")
  public ChangeQuantityResponse changeQuantity(
      @PathVariable Long id, @RequestBody ChangeQuantityRequest request) {
    return mealOrderService.changeQuantity(id, request.newQuantity());
  }

  @GetMapping("/{id}/history")
  public Map<String, List<QuantityChangeLog>> getQuantityHistory(@PathVariable Long id) {
    return Map.of("history", mealOrderService.getQuantityHistory(id));
  }
}
