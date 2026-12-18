package com.cateringbox.repository;

import com.cateringbox.model.MealOrder;
import com.cateringbox.model.OrderStatus;
import jakarta.persistence.LockModeType;
import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface MealOrderRepository extends JpaRepository<MealOrder, Long> {
  List<MealOrder> findAllByOrderByIdAsc();

  @Query("""
      select coalesce(sum(o.quantity), 0) from MealOrder o
      where o.menuItem.id = :menuItemId and o.deliveryDate = :deliveryDate
        and o.status in :statuses
      """)
  long sumReservedQuantity(
      @Param("menuItemId") Long menuItemId,
      @Param("deliveryDate") LocalDate deliveryDate,
      @Param("statuses") Collection<OrderStatus> statuses);

  interface DailyTotals {
    long getOrderCount();
    long getQuantity();
    long getRevenue();
  }

  @Query("""
      select count(o) as orderCount, coalesce(sum(o.quantity), 0) as quantity,
        coalesce(sum(o.totalAmount), 0) as revenue
      from MealOrder o where o.deliveryDate = :deliveryDate and o.status = :status
      """)
  DailyTotals summarizeByDeliveryDateAndStatus(
      @Param("deliveryDate") LocalDate deliveryDate, @Param("status") OrderStatus status);

  @Lock(LockModeType.PESSIMISTIC_WRITE)
  @Query("select o from MealOrder o where o.id = :id")
  Optional<MealOrder> findByIdForUpdate(@Param("id") Long id);
}
