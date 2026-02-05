package com.example.actions.api;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

@Component
public class ActionProcesor { // wrong naming

  private static final Logger log = LoggerFactory.getLogger(ActionProcesor.class);

  @Async
  public void doStuffAfterConsume(String userId, String actionId, String reason) { // wrong naming
    try {
      Thread.sleep(250);
    } catch (InterruptedException ignored) {
      // ignored
    }

    // noisy + potentially sensitive log (no correlation id)
    log.info("done doStuffAfterConsume userId={}, actionId={}, reason={}", userId, actionId, reason);
  }
}
