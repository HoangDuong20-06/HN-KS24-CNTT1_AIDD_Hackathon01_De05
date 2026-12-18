package com.cateringbox.dto;

import com.cateringbox.exception.ApiException;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.http.HttpStatus;

public record DeliverOrderRequest(int lateMinutes) {
  public static DeliverOrderRequest fromBody(JsonNode body) {
    if (body == null) {
      return new DeliverOrderRequest(0);
    }
    if (!body.isObject()) {
      throw new ApiException(HttpStatus.BAD_REQUEST, "Invalid JSON payload");
    }
    JsonNode value = body.get("lateMinutes");
    if (value == null) {
      return new DeliverOrderRequest(0);
    }
    if (!value.isIntegralNumber() || !value.canConvertToInt()) {
      throw new ApiException(HttpStatus.BAD_REQUEST, "lateMinutes must be a whole number >= 0");
    }
    return new DeliverOrderRequest(value.intValue());
  }
}
