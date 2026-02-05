package com.example.actions;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class ActionsApplication {
  public static void main(String[] args) {
    SpringApplication.run(ActionsApplication.class, args);
  }
}
