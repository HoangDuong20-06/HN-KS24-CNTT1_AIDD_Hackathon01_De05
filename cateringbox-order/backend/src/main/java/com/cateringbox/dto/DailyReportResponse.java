package com.cateringbox.dto;

import java.time.LocalDate;

public record DailyReportResponse(
    LocalDate date, long deliveredOrderCount, long deliveredQuantity, long occupancyRate, long revenue) {}
