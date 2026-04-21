package com.wuhu.equipment.web;

import com.wuhu.equipment.model.EquipmentCategory;
import com.wuhu.equipment.model.EquipmentItem;
import com.wuhu.equipment.service.EquipmentStore;
import com.wuhu.equipment.web.dto.BorrowRequest;
import com.wuhu.equipment.web.dto.CreateEquipmentRequest;
import com.wuhu.equipment.web.dto.PageResponse;
import com.wuhu.equipment.web.dto.ReturnRequest;
import com.wuhu.equipment.web.dto.UpdateEquipmentRequest;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/equipment")
public class EquipmentController {
  private final EquipmentStore store;

  public EquipmentController(EquipmentStore store) {
    this.store = store;
  }

  @GetMapping
  public PageResponse<EquipmentItem> list(
      @RequestParam(required = false) String q,
      @RequestParam(required = false) EquipmentCategory category,
      @RequestParam(defaultValue = "1") int page,
      @RequestParam(defaultValue = "10") int size
  ) {
    if (page < 1) page = 1;
    if (size < 1) size = 10;
    if (size > 100) size = 100;

    List<EquipmentItem> all = store.list(q, category);
    int from = Math.min((page - 1) * size, all.size());
    int to = Math.min(from + size, all.size());
    return new PageResponse<>(all.subList(from, to), all.size());
  }

  @GetMapping("/{id}")
  public EquipmentItem get(@PathVariable long id) {
    return store.get(id);
  }

  @PostMapping
  public EquipmentItem create(@Valid @RequestBody CreateEquipmentRequest req) {
    return store.create(req);
  }

  @PutMapping("/{id}")
  public EquipmentItem update(@PathVariable long id, @Valid @RequestBody UpdateEquipmentRequest req) {
    return store.update(id, req);
  }

  @PostMapping("/{id}/borrow")
  public EquipmentItem borrow(@PathVariable long id, @Valid @RequestBody BorrowRequest req) {
    return store.borrow(id, req);
  }

  @PostMapping("/{id}/return")
  public EquipmentItem returnItem(@PathVariable long id, @RequestBody(required = false) ReturnRequest req) {
    if (req == null) req = new ReturnRequest();
    return store.returnItem(id, req);
  }

  @DeleteMapping("/{id}")
  public void delete(@PathVariable long id) {
    store.delete(id);
  }
}
