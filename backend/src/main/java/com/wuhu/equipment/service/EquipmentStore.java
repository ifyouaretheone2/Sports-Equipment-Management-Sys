package com.wuhu.equipment.service;

import com.wuhu.equipment.model.EquipmentCategory;
import com.wuhu.equipment.model.EquipmentItem;
import com.wuhu.equipment.web.dto.CreateEquipmentRequest;
import com.wuhu.equipment.web.dto.UpdateEquipmentRequest;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicLong;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class EquipmentStore {
  private final CopyOnWriteArrayList<EquipmentItem> items = new CopyOnWriteArrayList<>();
  private final AtomicLong idSeq = new AtomicLong(1000);
  private final EquipmentStoreProperties props;
  private final EquipmentStorePersistence persistence;

  public EquipmentStore(EquipmentStoreProperties props) {
    this.props = props;
    this.persistence = new EquipmentStorePersistence();
    loadIfEnabled();
    seedIfEmpty();
  }

  public List<EquipmentItem> list(String q, EquipmentCategory category) {
    String query = StringUtils.hasText(q) ? q.trim().toLowerCase(Locale.ROOT) : null;
    return items.stream()
        .filter(it -> query == null
            || containsIgnoreCase(it.getName(), query)
            || containsIgnoreCase(it.getLocation(), query)
            || containsIgnoreCase(it.getStatus(), query))
        .filter(it -> category == null || category == it.getCategory())
        .sorted(Comparator.comparing(EquipmentItem::getId))
        .toList();
  }

  public EquipmentItem get(long id) {
    return items.stream()
        .filter(it -> Objects.equals(it.getId(), id))
        .findFirst()
        .orElseThrow(() -> new NotFoundException("Equipment not found: id=" + id));
  }

  public EquipmentItem create(CreateEquipmentRequest req) {
    EquipmentItem it = new EquipmentItem();
    it.setId(idSeq.incrementAndGet());
    it.setName(req.getName().trim());
    it.setCategory(req.getCategory());
    it.setQuantity(req.getQuantity());
    it.setLocation(blankToNull(req.getLocation()));
    it.setStatus(StringUtils.hasText(req.getStatus()) ? req.getStatus().trim() : "AVAILABLE");
    Instant now = Instant.now();
    it.setCreatedAt(now);
    it.setUpdatedAt(now);
    items.add(it);
    saveIfEnabled();
    return it;
  }

  public EquipmentItem update(long id, UpdateEquipmentRequest req) {
    EquipmentItem it = get(id);
    boolean changed = false;

    if (StringUtils.hasText(req.getName())) {
      it.setName(req.getName().trim());
      changed = true;
    }
    if (req.getCategory() != null) {
      it.setCategory(req.getCategory());
      changed = true;
    }
    if (req.getQuantity() != null) {
      it.setQuantity(req.getQuantity());
      changed = true;
    }
    if (req.getLocation() != null) {
      it.setLocation(blankToNull(req.getLocation()));
      changed = true;
    }
    if (req.getStatus() != null) {
      it.setStatus(blankToNull(req.getStatus()));
      changed = true;
    }

    if (changed) {
      it.setUpdatedAt(Instant.now());
      saveIfEnabled();
    }
    return it;
  }

  public void delete(long id) {
    boolean removed = items.removeIf(it -> Objects.equals(it.getId(), id));
    if (!removed) {
      throw new NotFoundException("Equipment not found: id=" + id);
    }
    saveIfEnabled();
  }

  public void clearAll() {
    items.clear();
    saveIfEnabled();
  }

  private void loadIfEnabled() {
    if (!props.isEnableFilePersistence()) return;
    Optional<List<EquipmentItem>> loaded = persistence.tryLoad(Path.of(props.getFilePath()));
    loaded.ifPresent(list -> {
      items.clear();
      items.addAll(list);
      long maxId = items.stream()
          .map(EquipmentItem::getId)
          .filter(Objects::nonNull)
          .mapToLong(Long::longValue)
          .max()
          .orElse(1000);
      idSeq.set(Math.max(maxId, 1000));
    });
  }

  private void saveIfEnabled() {
    if (!props.isEnableFilePersistence()) return;
    try {
      Path p = Path.of(props.getFilePath());
      if (p.getParent() != null) {
        Files.createDirectories(p.getParent());
      }
      persistence.save(p, new ArrayList<>(items));
    } catch (IOException e) {
      // 文件落盘失败不应导致 API 失败：保持“无数据库小系统”的可用性
      e.printStackTrace();
    }
  }

  private void seedIfEmpty() {
    if (!items.isEmpty()) return;
    CreateEquipmentRequest r1 = new CreateEquipmentRequest();
    r1.setName("篮球");
    r1.setCategory(EquipmentCategory.BALL);
    r1.setQuantity(12);
    r1.setLocation("器材室-A");
    r1.setStatus("AVAILABLE");
    create(r1);

    CreateEquipmentRequest r2 = new CreateEquipmentRequest();
    r2.setName("哑铃(10kg)");
    r2.setCategory(EquipmentCategory.FITNESS);
    r2.setQuantity(6);
    r2.setLocation("健身房");
    r2.setStatus("AVAILABLE");
    create(r2);

    CreateEquipmentRequest r3 = new CreateEquipmentRequest();
    r3.setName("羽毛球拍");
    r3.setCategory(EquipmentCategory.RACKET);
    r3.setQuantity(18);
    r3.setLocation("器材室-B");
    r3.setStatus("MAINTENANCE");
    create(r3);
  }

  private static boolean containsIgnoreCase(String s, String queryLower) {
    if (!StringUtils.hasText(s)) return false;
    return s.toLowerCase(Locale.ROOT).contains(queryLower);
  }

  private static String blankToNull(String s) {
    return StringUtils.hasText(s) ? s.trim() : null;
  }
}

