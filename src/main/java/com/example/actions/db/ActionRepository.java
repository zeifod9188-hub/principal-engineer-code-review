package com.example.actions.db;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ActionRepository extends JpaRepository<ActionEntity, String> {
  Optional<ActionEntity> findByIdAndUserId(String id, String userId);
}
