package com.wuhu.equipment.web.dto;

import com.wuhu.equipment.model.EquipmentCategory;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;

public class UpdateEquipmentRequest {
  @Size(max = 80)
  private String name;

  private EquipmentCategory category;

  @Min(0)
  private Integer quantity;

  @Size(max = 80)
  private String location;

  @Size(max = 40)
  private String status;

  public String getName() {
    return name;
  }

  public void setName(String name) {
    this.name = name;
  }

  public EquipmentCategory getCategory() {
    return category;
  }

  public void setCategory(EquipmentCategory category) {
    this.category = category;
  }

  public Integer getQuantity() {
    return quantity;
  }

  public void setQuantity(Integer quantity) {
    this.quantity = quantity;
  }

  public String getLocation() {
    return location;
  }

  public void setLocation(String location) {
    this.location = location;
  }

  public String getStatus() {
    return status;
  }

  public void setStatus(String status) {
    this.status = status;
  }
}

