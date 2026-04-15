package com.fanny.ofd;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ConvertRecordControllerTests {

  @Autowired
  private MockMvc mockMvc;

  @Autowired
  private ObjectMapper objectMapper;

  @Autowired
  private JdbcTemplate jdbcTemplate;

  @Test
  void shouldGenerateSuccessRecordAndSupportPageQueryAndDelete() throws Exception {
    String token = registerAndLogin("user" + randomSuffix(), "record-success@test.com");
    long sourceFileId = uploadFile(token, "record.ofd", MediaType.APPLICATION_OCTET_STREAM_VALUE, "ofd-record");
    long taskId = createTask(token, sourceFileId, "txt");

    waitTaskFinished(token, taskId);

    String today = LocalDate.now().toString();
    MvcResult pageResult = mockMvc.perform(get("/api/records")
        .header("Authorization", "Bearer " + token)
        .param("pageNum", "1")
        .param("pageSize", "10")
        .param("sourceFormat", "ofd")
        .param("targetFormat", "txt")
        .param("startTime", today)
        .param("endTime", today))
      .andExpect(status().isOk())
      .andExpect(jsonPath("$.code").value(200))
      .andExpect(jsonPath("$.data.total").value(1))
      .andExpect(jsonPath("$.data.list[0].taskId").value(taskId))
      .andExpect(jsonPath("$.data.list[0].taskStatus").value("SUCCESS"))
      .andExpect(jsonPath("$.data.list[0].downloadLink").exists())
      .andReturn();

    JsonNode listNode = objectMapper.readTree(pageResult.getResponse().getContentAsString())
      .path("data").path("list");
    long recordId = listNode.get(0).path("id").asLong();

    mockMvc.perform(get("/api/records/{id}", recordId)
        .header("Authorization", "Bearer " + token))
      .andExpect(status().isOk())
      .andExpect(jsonPath("$.code").value(200))
      .andExpect(jsonPath("$.data.fileName").value("record.ofd"))
      .andExpect(jsonPath("$.data.sourceFormat").value("ofd"))
      .andExpect(jsonPath("$.data.targetFormat").value("txt"));

    mockMvc.perform(delete("/api/records/{id}", recordId)
        .header("Authorization", "Bearer " + token))
      .andExpect(status().isOk())
      .andExpect(jsonPath("$.code").value(200));

    mockMvc.perform(get("/api/records/{id}", recordId)
        .header("Authorization", "Bearer " + token))
      .andExpect(status().isOk())
      .andExpect(jsonPath("$.code").value(404));
  }

  @Test
  void shouldGenerateFailedRecordAndForbidOtherUserAccess() throws Exception {
    String ownerToken = registerAndLogin("user" + randomSuffix(), "record-owner@test.com");
    long sourceFileId = uploadFile(ownerToken, "record.pdf", MediaType.APPLICATION_PDF_VALUE, "pdf-record");
    long taskId = createTask(ownerToken, sourceFileId, "txt");

    JsonNode taskNode = waitTaskFinished(ownerToken, taskId);
    Assertions.assertEquals("FAILED", taskNode.path("taskStatus").asText());

    MvcResult pageResult = mockMvc.perform(get("/api/records")
        .header("Authorization", "Bearer " + ownerToken))
      .andExpect(status().isOk())
      .andExpect(jsonPath("$.code").value(200))
      .andExpect(jsonPath("$.data.total").value(1))
      .andExpect(jsonPath("$.data.list[0].taskStatus").value("FAILED"))
      .andExpect(jsonPath("$.data.list[0].failReason").value(org.hamcrest.Matchers.containsString("不支持")))
      .andReturn();

    long recordId = objectMapper.readTree(pageResult.getResponse().getContentAsString())
      .path("data").path("list").get(0).path("id").asLong();

    String otherToken = registerAndLogin("user" + randomSuffix(), "record-other@test.com");
    mockMvc.perform(get("/api/records/{id}", recordId)
        .header("Authorization", "Bearer " + otherToken))
      .andExpect(status().isOk())
      .andExpect(jsonPath("$.code").value(403));
  }

  @Test
  void adminShouldViewAllRecords() throws Exception {
    String userToken = registerAndLogin("user" + randomSuffix(), "record-admin-view@test.com");
    long sourceFileId = uploadFile(userToken, "admin-view.ofd", MediaType.APPLICATION_OCTET_STREAM_VALUE, "admin-view");
    long taskId = createTask(userToken, sourceFileId, "pdf");

    waitTaskFinished(userToken, taskId);

    String adminUsername = "admin" + randomSuffix();
    String adminToken = registerAndLogin(adminUsername, adminUsername + "@test.com");
    jdbcTemplate.update("update `user` set role_code = 'ADMIN' where username = ?", adminUsername);
    adminToken = login(adminUsername, "123456");

    mockMvc.perform(get("/api/records")
        .header("Authorization", "Bearer " + adminToken)
        .param("pageNum", "1")
        .param("pageSize", "20"))
      .andExpect(status().isOk())
      .andExpect(jsonPath("$.code").value(200))
      .andExpect(jsonPath("$.data.total").value(org.hamcrest.Matchers.greaterThanOrEqualTo(1)));
  }

  private JsonNode waitTaskFinished(String token, long taskId) throws Exception {
    JsonNode taskNode = null;
    for (int i = 0; i < 20; i++) {
      MvcResult taskResult = mockMvc.perform(get("/api/tasks/{id}", taskId)
          .header("Authorization", "Bearer " + token))
        .andExpect(status().isOk())
        .andReturn();

      taskNode = objectMapper.readTree(taskResult.getResponse().getContentAsString()).path("data");
      String status = taskNode.path("taskStatus").asText();
      if ("SUCCESS".equals(status) || "FAILED".equals(status)) {
        return taskNode;
      }
      Thread.sleep(200);
    }
    return taskNode;
  }

  private long createTask(String token, long sourceFileId, String targetFormat) throws Exception {
    Map<String, Object> createBody = new HashMap<>();
    createBody.put("sourceFileId", sourceFileId);
    createBody.put("targetFormat", targetFormat);

    MvcResult createResult = mockMvc.perform(post("/api/tasks")
        .header("Authorization", "Bearer " + token)
        .contentType(MediaType.APPLICATION_JSON)
        .content(objectMapper.writeValueAsString(createBody)))
      .andExpect(status().isOk())
      .andExpect(jsonPath("$.code").value(200))
      .andReturn();

    return objectMapper.readTree(createResult.getResponse().getContentAsString())
      .path("data").path("task").path("id").asLong();
  }

  private long uploadFile(String token, String fileName, String contentType, String content) throws Exception {
    MockMultipartFile file = new MockMultipartFile("file", fileName, contentType, content.getBytes());
    MvcResult uploadResult = mockMvc.perform(multipart("/api/files/upload")
        .file(file)
        .header("Authorization", "Bearer " + token))
      .andExpect(status().isOk())
      .andReturn();

    return objectMapper.readTree(uploadResult.getResponse().getContentAsString())
      .path("data").path("id").asLong();
  }

  private String registerAndLogin(String username, String email) throws Exception {
    Map<String, Object> registerBody = new HashMap<>();
    registerBody.put("username", username);
    registerBody.put("password", "123456");
    registerBody.put("nickname", "记录用户");
    registerBody.put("email", email);

    mockMvc.perform(post("/api/auth/register")
        .contentType(MediaType.APPLICATION_JSON)
        .content(objectMapper.writeValueAsString(registerBody)))
      .andExpect(status().isOk());

    return login(username, "123456");
  }

  private String login(String username, String password) throws Exception {
    Map<String, Object> loginBody = new HashMap<>();
    loginBody.put("username", username);
    loginBody.put("password", password);

    MvcResult loginResult = mockMvc.perform(post("/api/auth/login")
        .contentType(MediaType.APPLICATION_JSON)
        .content(objectMapper.writeValueAsString(loginBody)))
      .andExpect(status().isOk())
      .andReturn();

    return objectMapper.readTree(loginResult.getResponse().getContentAsString())
      .path("data").path("token").asText();
  }

  private String randomSuffix() {
    return UUID.randomUUID().toString().replace("-", "").substring(0, 8);
  }
}
