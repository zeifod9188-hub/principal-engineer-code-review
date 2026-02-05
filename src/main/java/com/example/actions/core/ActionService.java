package com.example.actions.core;

import com.example.actions.db.ActionEntity;
import com.example.actions.db.ActionRepository;
import com.example.actions.db.ActionStatus;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
public class ActionService {

  private final ActionRepository repository;

  public ActionService(ActionRepository repository) {
    this.repository = repository;
  }

  @Transactional
  public ActionEntity create(String userId, String type) {
    ActionEntity e = new ActionEntity();
    e.setUserId(userId);
    e.setType(type);
    return repository.save(e);
  }

  @Transactional
  public OperationResult operate(String userId, String actionId, OperationRequest req) {
    ActionEntity e = repository.findByIdAndUserId(actionId, userId)
        .orElseThrow(() -> new IllegalArgumentException("Action not found"));

    return switch (req.operation()) {
      case "DISMISS" -> dismiss(e);
      case "CONSUME" -> consume(e, req.consumeReason());
      default -> new OperationResult(actionId, e.getStatus().name(), "Unsupported operation");
    };
  }

  private OperationResult dismiss(ActionEntity e) {
    if (e.getStatus() == ActionStatus.DISMISSED) {
      return new OperationResult(e.getId(), e.getStatus().name(), "Already dismissed");
    }
    e.setStatus(ActionStatus.DISMISSED);
    e.setUpdatedAt(Instant.now());
    repository.save(e);
    return new OperationResult(e.getId(), e.getStatus().name(), "Dismissed");
  }

  private OperationResult consume(ActionEntity e, String reason) {
    if (e.getStatus() == ActionStatus.CONSUMED) {
      return new OperationResult(e.getId(), e.getStatus().name(), "Already consumed");
    }
    e.setStatus(ActionStatus.CONSUMED);
    e.setUpdatedAt(Instant.now());
    repository.save(e);
    return new OperationResult(e.getId(), e.getStatus().name(), "Consumed" + (reason != null ? (": " + reason) : ""));
  }
}
