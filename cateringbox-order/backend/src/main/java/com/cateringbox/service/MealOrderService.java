package com.cateringbox.service;

import com.cateringbox.dto.ChangeQuantityResponse;
import com.cateringbox.dto.CreateOrderRequest;
import com.cateringbox.dto.DailyReportResponse;
import com.cateringbox.exception.ApiException;
import com.cateringbox.model.MealOrder;
import com.cateringbox.model.MenuItem;
import com.cateringbox.model.OrderStatus;
import com.cateringbox.model.QuantityChangeLog;
import com.cateringbox.repository.MealOrderRepository;
import com.cateringbox.repository.MenuItemRepository;
import com.cateringbox.repository.QuantityChangeLogRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MealOrderService {
  public static final int MIN_ORDER_QUANTITY = 5;
  private static final int MAX_ADDED_QUANTITY = 30;
  private static final int MAX_QUANTITY_CHANGES = 2;
  private static final int FULL_PRICE_PORTIONS = 10;
  private static final int SERVICE_FEE_PERCENT = 5;
  private static final int VAT_PERCENT = 8;
  private static final int MAX_SERVICE_FEE = 150_000;
  private static final int SERVICE_FEE_WAIVER_MINUTES = 30;
  private static final int DONG_PER_THOUSAND = 1_000;
  private static final List<OrderStatus> RESERVING_STATUSES =
      List.of(OrderStatus.PENDING, OrderStatus.CONFIRMED, OrderStatus.DELIVERED);

  private final MealOrderRepository mealOrderRepository;
  private final MenuItemRepository menuItemRepository;
  private final QuantityChangeLogRepository quantityChangeLogRepository;
  private final String configuredToday;

  public MealOrderService(
      MealOrderRepository mealOrderRepository,
      MenuItemRepository menuItemRepository,
      QuantityChangeLogRepository quantityChangeLogRepository,
      @Value("${cateringbox.today}") String configuredToday) {
    this.mealOrderRepository = mealOrderRepository;
    this.menuItemRepository = menuItemRepository;
    this.quantityChangeLogRepository = quantityChangeLogRepository;
    this.configuredToday = configuredToday;
  }

  public LocalDate getToday() {
    return LocalDate.parse(configuredToday);
  }

  public LocalDate parseStrictDate(String rawDate, String fieldName) {
    if (rawDate == null || !rawDate.matches("^\\d{4}-\\d{2}-\\d{2}$")) {
      throw new ApiException(HttpStatus.BAD_REQUEST, fieldName + " must be a valid YYYY-MM-DD date");
    }
    try {
      return LocalDate.parse(rawDate);
    } catch (DateTimeParseException ex) {
      throw new ApiException(HttpStatus.BAD_REQUEST, fieldName + " is not a valid calendar date");
    }
  }

  public List<MenuItem> listMenuItems() {
    return menuItemRepository.findAllByOrderByIdAsc();
  }

  public List<MealOrder> listOrders(String statusFilter, String dateFilter) {
    OrderStatus status = parseStatusFilter(statusFilter);
    LocalDate date = dateFilter == null || dateFilter.isEmpty()
        ? null
        : parseStrictDate(dateFilter, "date");
    return mealOrderRepository.findAllByOrderByIdAsc().stream()
        .filter(order -> status == null || order.getStatus() == status)
        .filter(order -> date == null || order.getDeliveryDate().equals(date))
        .toList();
  }

  private OrderStatus parseStatusFilter(String statusFilter) {
    if (statusFilter == null || statusFilter.isEmpty()) {
      return null;
    }
    try {
      return OrderStatus.valueOf(statusFilter);
    } catch (IllegalArgumentException ex) {
      throw new ApiException(HttpStatus.BAD_REQUEST, "Invalid status filter");
    }
  }

  // Call this inside the write transaction after locking the menu item.
  private int calculateRemainingQuantity(MenuItem menuItem, LocalDate deliveryDate) {
    long reserved = mealOrderRepository.sumReservedQuantity(
        menuItem.getId(), deliveryDate, RESERVING_STATUSES);
    return (int) Math.max(0L, menuItem.getDailyLimit() - reserved);
  }

  @Transactional
  public MealOrder createOrder(CreateOrderRequest request) {
    if (request == null || request.getCompanyName() == null || request.getCompanyName().isBlank()) {
      throw new ApiException(HttpStatus.BAD_REQUEST, "companyName is required");
    }
    if (request.getMenuItemId() == null) {
      throw new ApiException(HttpStatus.BAD_REQUEST, "menuItemId is required");
    }
    String companyName = request.getCompanyName().trim();
    if (companyName.codePointCount(0, companyName.length()) > 100) {
      throw new ApiException(HttpStatus.BAD_REQUEST, "companyName must be at most 100 characters");
    }
    MenuItem menuItem = menuItemRepository.findByIdForUpdate(request.getMenuItemId())
        .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Menu item not found"));
    LocalDate deliveryDate = parseStrictDate(request.getDeliveryDate(), "deliveryDate");
    if (!deliveryDate.isAfter(getToday())) {
      throw new ApiException(HttpStatus.BAD_REQUEST, "deliveryDate must be after today");
    }
    Integer quantity = request.getQuantity();
    if (quantity == null || quantity < MIN_ORDER_QUANTITY) {
      throw new ApiException(HttpStatus.BAD_REQUEST, "quantity must be a whole number >= 5");
    }
    int remaining = calculateRemainingQuantity(menuItem, deliveryDate);
    if (quantity > remaining) {
      throw new ApiException(HttpStatus.CONFLICT, "Not enough remaining portions (" + remaining + " left)");
    }
    long baseAmount = (long) quantity * menuItem.getUnitPrice();
    if (baseAmount > Integer.MAX_VALUE || baseAmount < Integer.MIN_VALUE) {
      throw new ApiException(HttpStatus.BAD_REQUEST, "baseAmount is outside the supported range");
    }

    MealOrder order = new MealOrder();
    order.setMenuItem(menuItem);
    order.setCompanyName(companyName);
    order.setDeliveryDate(deliveryDate);
    order.setQuantity(quantity);
    order.setUnitPrice(menuItem.getUnitPrice());
    order.setBaseAmount((int) baseAmount);
    order.setStatus(OrderStatus.PENDING);
    return mealOrderRepository.save(order);
  }

  @Transactional
  public MealOrder confirmOrder(Long id) {
    MealOrder order = findOrderForUpdate(id);
    if (order.getStatus() != OrderStatus.PENDING) {
      throw new ApiException(HttpStatus.CONFLICT, "Only pending orders can be confirmed");
    }
    if (order.getDeliveryDate().isBefore(getToday())) {
      throw new ApiException(HttpStatus.CONFLICT, "deliveryDate is before today");
    }

    order.setStatus(OrderStatus.CONFIRMED);
    return mealOrderRepository.save(order);
  }

  @Transactional
  public MealOrder deliverOrder(Long id, int lateMinutes) {
    if (lateMinutes < 0) {
      throw new ApiException(HttpStatus.BAD_REQUEST, "lateMinutes must be a whole number >= 0");
    }
    MealOrder order = findOrderForUpdate(id);
    if (order.getStatus() != OrderStatus.CONFIRMED) {
      throw new ApiException(HttpStatus.CONFLICT, "Only confirmed orders can be delivered");
    }
    LocalDate today = getToday();
    if (!order.getDeliveryDate().equals(today)) {
      throw new ApiException(HttpStatus.CONFLICT, "deliveryDate must be today");
    }

    long subtotal = (long) order.getBaseAmount() + order.getAddedAmount();
    long serviceFee = lateMinutes >= SERVICE_FEE_WAIVER_MINUTES ? 0
        : Math.min(MAX_SERVICE_FEE, roundPercentageToThousands(subtotal, SERVICE_FEE_PERCENT, RoundingMode.CEILING));
    long vatAmount = roundPercentageToThousands(subtotal + serviceFee, VAT_PERCENT, RoundingMode.HALF_UP);
    long totalAmount = subtotal + serviceFee + vatAmount;
    if (totalAmount > Integer.MAX_VALUE || totalAmount < Integer.MIN_VALUE) {
      throw new ApiException(HttpStatus.BAD_REQUEST, "totalAmount is outside the supported range");
    }

    order.setLateMinutes(lateMinutes);
    order.setServiceFee((int) serviceFee);
    order.setVatAmount((int) vatAmount);
    order.setTotalAmount((int) totalAmount);
    order.setStatus(OrderStatus.DELIVERED);
    order.setDeliveredDate(today);
    return mealOrderRepository.save(order);
  }

  @Transactional(readOnly = true)
  public DailyReportResponse getDailyReport(String dateFilter) {
    LocalDate date = parseStrictDate(dateFilter, "date");
    MealOrderRepository.DailyTotals totals =
        mealOrderRepository.summarizeByDeliveryDateAndStatus(date, OrderStatus.DELIVERED);
    long totalCapacity = menuItemRepository.sumDailyCapacity();
    long occupancyRate = totalCapacity == 0 ? 0
        : BigDecimal.valueOf(totals.getQuantity()).scaleByPowerOfTen(2)
            .divide(BigDecimal.valueOf(totalCapacity), 0, RoundingMode.HALF_UP).longValueExact();
    return new DailyReportResponse(date, totals.getOrderCount(), totals.getQuantity(), occupancyRate, totals.getRevenue());
  }

  private long roundPercentageToThousands(long amount, int percent, RoundingMode roundingMode) {
    return BigDecimal.valueOf(amount).multiply(BigDecimal.valueOf(percent))
        .divide(BigDecimal.valueOf(100L * DONG_PER_THOUSAND), 0, roundingMode).longValueExact()
        * DONG_PER_THOUSAND;
  }

  // Read the latest committed reservations after acquiring the menu item lock.
  @Transactional(isolation = Isolation.READ_COMMITTED)
  public ChangeQuantityResponse changeQuantity(Long id, Integer newQuantity) {
    MealOrder order = findOrderForUpdate(id);
    if (order.getStatus() != OrderStatus.PENDING && order.getStatus() != OrderStatus.CONFIRMED) {
      throw new ApiException(HttpStatus.CONFLICT, "Only pending or confirmed orders can add portions");
    }

    int oldQuantity = order.getQuantity();
    long difference = newQuantity == null ? 0 : (long) newQuantity - oldQuantity;
    if (difference < 1 || difference > MAX_ADDED_QUANTITY) {
      throw new ApiException(HttpStatus.BAD_REQUEST, "newQuantity must add 1 to 30 whole portions");
    }
    int addedQuantity = (int) difference;

    LocalDate today = getToday();
    LocalDate deliveryDate = order.getDeliveryDate();
    if (!deliveryDate.isAfter(today)) {
      throw new ApiException(HttpStatus.CONFLICT, "deliveryDate must be after today");
    }
    if (deliveryDate.equals(today.plusDays(1))) {
      throw new ApiException(HttpStatus.CONFLICT, "Kitchen cutoff has passed");
    }
    if (order.getModifyCount() >= MAX_QUANTITY_CHANGES) {
      throw new ApiException(HttpStatus.CONFLICT, "Order has already added portions twice");
    }

    MenuItem menuItem = menuItemRepository.findByIdForUpdate(order.getMenuItem().getId())
        .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Menu item not found"));
    int remaining = calculateRemainingQuantity(menuItem, deliveryDate);
    if (addedQuantity > remaining) {
      throw new ApiException(HttpStatus.CONFLICT, "Not enough remaining portions (" + remaining + " left)");
    }

    long fee = calculateQuantityChangeFee(addedQuantity, order.getUnitPrice());
    long addedAmount = order.getAddedAmount() + fee;
    if (addedAmount > Integer.MAX_VALUE || addedAmount < Integer.MIN_VALUE) {
      throw new ApiException(HttpStatus.BAD_REQUEST, "addedAmount is outside the supported range");
    }
    order.setQuantity(newQuantity);
    order.setModifyCount(order.getModifyCount() + 1);
    order.setAddedAmount((int) addedAmount);
    MealOrder updated = mealOrderRepository.save(order);
    quantityChangeLogRepository.save(new QuantityChangeLog(updated, oldQuantity, newQuantity, fee, today));

    return new ChangeQuantityResponse(updated, fee, quantityChangeLogRepository.findAllByOrderIdOrderByIdAsc(id));
  }

  public List<QuantityChangeLog> getQuantityHistory(Long id) {
    if (!mealOrderRepository.existsById(id)) {
      throw new ApiException(HttpStatus.NOT_FOUND, "Order not found");
    }
    return quantityChangeLogRepository.findAllByOrderIdOrderByIdAsc(id);
  }

  private MealOrder findOrderForUpdate(Long id) {
    return mealOrderRepository.findByIdForUpdate(id)
        .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Order not found"));
  }

  private long calculateQuantityChangeFee(int addedQuantity, int unitPrice) {
    int fullPriceQuantity = Math.min(FULL_PRICE_PORTIONS, addedQuantity);
    int discountedQuantity = addedQuantity - fullPriceQuantity;
    long feeInTenths = (long) unitPrice * (fullPriceQuantity * 10 + discountedQuantity * 9);
    return (feeInTenths + 5) / 10;
  }
}
