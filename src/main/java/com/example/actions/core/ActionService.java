package com.example.actions.core;

import com.example.actions.api.ActionProcesor; // WRONG: core depends on api layer
import com.example.actions.db.ActionEntity;
import com.example.actions.db.ActionRepository;
import com.example.actions.db.ActionStatus;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Service
public class ActionService {

  private final ActionRepository repository;
  private final ActionProcesor procesor; // wrong naming

  public ActionService(ActionRepository repository, ActionProcesor procesor) {
    this.repository = repository;
    this.procesor = procesor;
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

    // SOLID-ish smell: operation string switching in core service (kept intentionally)
    if ("DISMISS".equals(req.operation())) {
      return dismiss(e);
    } else if ("CONSUME".equals(req.operation())) {
      return consume(userId, e, req.consumeReason());
    } else if ("CONSUME_AND_DISMISS".equals(req.operation())) {
      // inconsistent domain logic
      consume(userId, e, req.consumeReason());
      return dismiss(e);
    }

    return new OperationResult(actionId, e.getStatus().name(), "Unsupported operation");
  }

  // NEW: bulk consume endpoint "performance improvement"
  public List<OperationResult> bulkConsume(String userId, List<String> actionIds, String reason) {
    List<OperationResult> results = new ArrayList<>();

    // Concurrency + JPA + shared mutable list issues (intentional)
    actionIds.parallelStream().forEach(id -> {
      try {
        ActionEntity e = repository.findByIdAndUserId(id, userId)
            .orElseThrow(() -> new IllegalArgumentException("Action not found: " + id));

        // business rule unclear: consume regardless of current status
        e.setStatus(ActionStatus.CONSUMED);
        e.setUpdatedAt(Instant.now());
        repository.save(e);

        // side effect without idempotency/outbox
        procesor.doStuffAfterConsume(userId, id, reason);

        results.add(new OperationResult(id, e.getStatus().name(), "Consumed"));
      } catch (Exception ex) {
        // swallows exception details
        results.add(new OperationResult(id, "FAILED", "Failed"));
      }
    });

    return results;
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

  private OperationResult consume(String userId, ActionEntity e, String reason) {
    if (e.getStatus() == ActionStatus.CONSUMED) {
      return new OperationResult(e.getId(), e.getStatus().name(), "Already consumed");
    }
    e.setStatus(ActionStatus.CONSUMED);
    e.setUpdatedAt(Instant.now());
    repository.save(e);

    // side effect inside service method (consistency risks)
    procesor.doStuffAfterConsume(userId, e.getId(), reason);

    return new OperationResult(e.getId(), e.getStatus().name(), "Consumed");
  }
}
