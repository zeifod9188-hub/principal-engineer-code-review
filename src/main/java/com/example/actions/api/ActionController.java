package com.example.actions.api;

import com.example.actions.core.ActionService;
import com.example.actions.core.OperationRequest;
import com.example.actions.core.OperationResult;
import com.example.actions.db.ActionEntity;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/actions")
public class ActionController {

  private final ActionService service;

  public ActionController(ActionService service) {
    this.service = service;
  }

  @PostMapping
  public ResponseEntity<ActionEntity> create(@RequestHeader("X-User-Id") @NotBlank String userId,
                                             @RequestParam @NotBlank String type) {
    return ResponseEntity.ok(service.create(userId, type));
  }

  @PostMapping("/{id}/operate")
  public ResponseEntity<OperationResult> operate(@RequestHeader("X-User-Id") @NotBlank String userId,
                                                 @PathVariable("id") String actionId,
                                                 @Valid @RequestBody OperationRequest req) {
    return ResponseEntity.ok(service.operate(userId, actionId, req));
  }

  // NEW: bulk consume endpoint
  @PostMapping("/bulk-consume")
  public ResponseEntity<List<OperationResult>> bulkConsume(@RequestHeader("X-User-Id") @NotBlank String userId,
                                                           @RequestParam(required = false) String reason,
                                                           @RequestBody List<String> actionIds) {
    return ResponseEntity.ok(service.bulkConsume(userId, actionIds, reason));
  }
}
