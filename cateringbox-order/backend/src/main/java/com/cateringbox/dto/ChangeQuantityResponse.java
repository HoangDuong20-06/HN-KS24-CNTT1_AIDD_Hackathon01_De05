package com.cateringbox.dto;

import com.cateringbox.model.MealOrder;
import com.cateringbox.model.QuantityChangeLog;
import java.util.List;

public record ChangeQuantityResponse(MealOrder order, long fee, List<QuantityChangeLog> history) {}
