package com.cateringbox.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDate;

@Entity
@Table(name = "quantity_change_logs", indexes = @Index(
    name = "idx_quantity_change_logs_order_id", columnList = "order_id,id"))
public class QuantityChangeLog {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "order_id", nullable = false)
  private MealOrder order;

  @Column(name = "old_quantity", nullable = false)
  private int oldQuantity;

  @Column(name = "new_quantity", nullable = false)
  private int newQuantity;

  @Column(name = "added_quantity", nullable = false)
  private int addedQuantity;

  @Column(nullable = false)
  private long fee;

  @Column(name = "changed_date", nullable = false)
  private LocalDate createdDate;

  protected QuantityChangeLog() {}

  public QuantityChangeLog(MealOrder order, int oldQuantity, int newQuantity, long fee, LocalDate createdDate) {
    this.order = order;
    this.oldQuantity = oldQuantity;
    this.newQuantity = newQuantity;
    this.addedQuantity = newQuantity - oldQuantity;
    this.fee = fee;
    this.createdDate = createdDate;
  }

  public Long getId() { return id; }
  public int getOldQuantity() { return oldQuantity; }
  public int getNewQuantity() { return newQuantity; }
  public int getAddedQuantity() { return addedQuantity; }
  public long getFee() { return fee; }

  @JsonProperty("changedDate")
  public LocalDate getCreatedDate() { return createdDate; }
}
