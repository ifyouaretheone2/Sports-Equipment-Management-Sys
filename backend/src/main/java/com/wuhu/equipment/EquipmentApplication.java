package com.wuhu.equipment;

import com.wuhu.equipment.service.EquipmentStoreProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties(EquipmentStoreProperties.class)
public class EquipmentApplication {
  public static void main(String[] args) {
    SpringApplication.run(EquipmentApplication.class, args);
  }
}

