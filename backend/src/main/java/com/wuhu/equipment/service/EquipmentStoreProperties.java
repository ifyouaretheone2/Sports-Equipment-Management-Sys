package com.wuhu.equipment.service;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.storage")
public class EquipmentStoreProperties {
  private boolean enableFilePersistence = false;
  private String filePath = "./data/equipment.json";

  public boolean isEnableFilePersistence() {
    return enableFilePersistence;
  }

  public void setEnableFilePersistence(boolean enableFilePersistence) {
    this.enableFilePersistence = enableFilePersistence;
  }

  public String getFilePath() {
    return filePath;
  }

  public void setFilePath(String filePath) {
    this.filePath = filePath;
  }
}

