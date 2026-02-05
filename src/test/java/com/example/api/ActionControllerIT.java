package com.example.actions.api;

import com.example.actions.core.OperationRequest;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class ActionControllerIT {

  @Autowired MockMvc mvc;
  @Autowired ObjectMapper om;

  @Test
  void create_and_consume_happyPath() throws Exception {
    // create
    String createResponse = mvc.perform(post("/actions")
            .header("X-User-Id", "u1")
            .param("type", "WELCOME")
            .accept(MediaType.APPLICATION_JSON))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").exists())
        .andReturn()
        .getResponse()
        .getContentAsString();

    String id = om.readTree(createResponse).get("id").asText();

    // consume
    OperationRequest req = new OperationRequest("CONSUME", "test-reason");
    mvc.perform(post("/actions/" + id + "/operate")
            .header("X-User-Id", "u1")
            .contentType(MediaType.APPLICATION_JSON)
            .content(om.writeValueAsString(req)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.actionId").value(id))
        .andExpect(jsonPath("$.status").value("CONSUMED"));
  }
}
