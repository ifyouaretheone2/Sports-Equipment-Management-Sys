package com.wuhu.equipment.web.dto;

import com.wuhu.equipment.model.EquipmentCategory;
import com.wuhu.equipment.model.EquipmentStatus;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class CreateEquipmentRequest {
  @NotBlank
  @Size(max = 80)
  private String name;

  @NotNull
  private EquipmentCategory category;

  @NotNull
  @Min(0)
  private Integer quantity;

  @Size(max = 80)
  private String location;

  private EquipmentStatus status;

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

  public EquipmentStatus getStatus() {
    return status;
  }

  public void setStatus(EquipmentStatus status) {
    this.status = status;
  }
}
