package com.example.actions.db;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "actions")
public class ActionEntity {
  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  private String id;

  @Column(nullable = false)
  private String userId;

  @Column(nullable = false)
  private String type;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private ActionStatus status = ActionStatus.NEW;

  @Column(nullable = false)
  private Instant createdAt = Instant.now();

  private Instant updatedAt;

  // getters/setters
  public String getId() { return id; }
  public String getUserId() { return userId; }
  public void setUserId(String userId) { this.userId = userId; }
  public String getType() { return type; }
  public void setType(String type) { this.type = type; }
  public ActionStatus getStatus() { return status; }
  public void setStatus(ActionStatus status) { this.status = status; }
  public Instant getCreatedAt() { return createdAt; }
  public Instant getUpdatedAt() { return updatedAt; }
  public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
}
