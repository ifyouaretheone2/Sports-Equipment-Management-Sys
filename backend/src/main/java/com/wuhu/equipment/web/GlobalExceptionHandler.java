package com.wuhu.equipment.web;

import com.wuhu.equipment.service.NotFoundException;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

  @ExceptionHandler(NotFoundException.class)
  public ResponseEntity<?> handleNotFound(NotFoundException e) {
    return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error("NOT_FOUND", e.getMessage()));
  }

  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<?> handleValidation(MethodArgumentNotValidException e) {
    String msg = e.getBindingResult().getFieldErrors().stream()
        .findFirst()
        .map(fe -> fe.getField() + " " + fe.getDefaultMessage())
        .orElse("Validation failed");
    return ResponseEntity.badRequest().body(error("VALIDATION_ERROR", msg));
  }

  @ExceptionHandler(IllegalStateException.class)
  public ResponseEntity<?> handleIllegalState(IllegalStateException e) {
    return ResponseEntity.badRequest().body(error("BAD_STATE", e.getMessage()));
  }

  @ExceptionHandler(IllegalArgumentException.class)
  public ResponseEntity<?> handleIllegalArgument(IllegalArgumentException e) {
    return ResponseEntity.badRequest().body(error("BAD_ARGUMENT", e.getMessage()));
  }

  @ExceptionHandler(HttpMessageNotReadableException.class)
  public ResponseEntity<?> handleMessageNotReadable(HttpMessageNotReadableException e) {
    String msg = "请求参数格式错误";
    Throwable cause = e.getMostSpecificCause();
    if (cause != null && cause.getMessage() != null) {
      if (cause.getMessage().contains("EquipmentStatus")) {
        msg = "无效的状态值";
      } else if (cause.getMessage().contains("EquipmentCategory")) {
        msg = "无效的分类值";
      } else if (cause.getMessage().contains("Instant") || cause.getMessage().contains("parse")) {
        msg = "日期时间格式错误";
      }
    }
    return ResponseEntity.badRequest().body(error("BAD_REQUEST", msg));
  }

  @ExceptionHandler(Exception.class)
  public ResponseEntity<?> handleOther(Exception e) {
    e.printStackTrace();
    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
        .body(error("INTERNAL_ERROR", "Server error"));
  }

  private static Map<String, Object> error(String code, String message) {
    Map<String, Object> m = new LinkedHashMap<>();
    m.put("code", code);
    m.put("message", message);
    return m;
  }
}

