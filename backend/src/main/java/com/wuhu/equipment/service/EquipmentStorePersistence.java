package com.wuhu.equipment.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.wuhu.equipment.model.EquipmentItem;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

final class EquipmentStorePersistence {
  private final ObjectMapper mapper;

  EquipmentStorePersistence() {
    this.mapper = new ObjectMapper();
    this.mapper.registerModule(new JavaTimeModule());
  }

  Optional<List<EquipmentItem>> tryLoad(Path path) {
    try {
      if (!Files.exists(path)) return Optional.empty();
      byte[] bytes = Files.readAllBytes(path);
      if (bytes.length == 0) return Optional.empty();
      List<EquipmentItem> list = mapper.readValue(bytes, new TypeReference<>() {});
      return Optional.of(list);
    } catch (Exception e) {
      e.printStackTrace();
      return Optional.empty();
    }
  }

  void save(Path path, List<EquipmentItem> list) throws IOException {
    byte[] bytes = mapper.writerWithDefaultPrettyPrinter().writeValueAsBytes(list);
    Files.write(path, bytes);
  }
}

