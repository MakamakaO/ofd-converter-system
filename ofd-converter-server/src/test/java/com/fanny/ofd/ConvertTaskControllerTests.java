package com.fanny.ofd;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.ByteArrayOutputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ConvertTaskControllerTests {

  @Autowired
  private MockMvc mockMvc;

  @Autowired
  private ObjectMapper objectMapper;

  @Test
  void shouldCreateTaskAndEventuallyConvertSuccess() throws Exception {
    String token = registerAndLogin("user" + randomSuffix(), "task@test.com");
    long sourceFileId = uploadFile(token, "demo.ofd", MediaType.APPLICATION_OCTET_STREAM_VALUE, "ofd-demo");

    Map<String, Object> createBody = new HashMap<>();
    createBody.put("sourceFileId", sourceFileId);
    createBody.put("targetFormat", "txt");

    MvcResult createResult = mockMvc.perform(post("/api/tasks")
        .header("Authorization", "Bearer " + token)
        .contentType(MediaType.APPLICATION_JSON)
        .content(objectMapper.writeValueAsString(createBody)))
      .andExpect(status().isOk())
      .andExpect(jsonPath("$.code").value(200))
      .andExpect(jsonPath("$.data.task.taskStatus").value("WAITING"))
      .andReturn();

    long taskId = objectMapper.readTree(createResult.getResponse().getContentAsString())
      .path("data").path("task").path("id").asLong();

    JsonNode finalTask = waitTaskFinished(token, taskId);
    org.junit.jupiter.api.Assertions.assertEquals("SUCCESS", finalTask.path("taskStatus").asText());
    org.junit.jupiter.api.Assertions.assertTrue(finalTask.path("resultFilePath").asText().length() > 0);
    org.junit.jupiter.api.Assertions.assertTrue(finalTask.path("resultFileId").asLong() > 0);

    mockMvc.perform(get("/api/tasks")
        .header("Authorization", "Bearer " + token))
      .andExpect(status().isOk())
      .andExpect(jsonPath("$.data[0].id").value(taskId));
  }

  @Test
  void shouldRejectUnsupportedConversionRelation() throws Exception {
    String token = registerAndLogin("user" + randomSuffix(), "unsupported@test.com");
    long sourceFileId = uploadFile(token, "demo.pdf", MediaType.APPLICATION_PDF_VALUE, "pdf-demo");

    Map<String, Object> createBody = new HashMap<>();
    createBody.put("sourceFileId", sourceFileId);
    createBody.put("targetFormat", "txt");

    MvcResult createResult = mockMvc.perform(post("/api/tasks")
        .header("Authorization", "Bearer " + token)
        .contentType(MediaType.APPLICATION_JSON)
        .content(objectMapper.writeValueAsString(createBody)))
      .andExpect(status().isOk())
      .andReturn();

    long taskId = objectMapper.readTree(createResult.getResponse().getContentAsString())
      .path("data").path("task").path("id").asLong();

    JsonNode finalTask = waitTaskFinished(token, taskId);
    org.junit.jupiter.api.Assertions.assertEquals("FAILED", finalTask.path("taskStatus").asText());
    org.junit.jupiter.api.Assertions.assertTrue(finalTask.path("failReason").asText().contains("不支持"));
  }

  @Test
  void shouldForbidOtherUserAccessTask() throws Exception {
    String ownerToken = registerAndLogin("user" + randomSuffix(), "owner@test.com");
    long sourceFileId = uploadFile(ownerToken, "owner.ofd", MediaType.APPLICATION_OCTET_STREAM_VALUE, "owner-data");

    Map<String, Object> createBody = new HashMap<>();
    createBody.put("sourceFileId", sourceFileId);
    createBody.put("targetFormat", "pdf");

    MvcResult createResult = mockMvc.perform(post("/api/tasks")
        .header("Authorization", "Bearer " + ownerToken)
        .contentType(MediaType.APPLICATION_JSON)
        .content(objectMapper.writeValueAsString(createBody)))
      .andExpect(status().isOk())
      .andReturn();

    long taskId = objectMapper.readTree(createResult.getResponse().getContentAsString())
      .path("data").path("task").path("id").asLong();

    String otherToken = registerAndLogin("user" + randomSuffix(), "other-user@test.com");
    mockMvc.perform(get("/api/tasks/{id}", taskId)
        .header("Authorization", "Bearer " + otherToken))
      .andExpect(status().isOk())
      .andExpect(jsonPath("$.code").value(403));
  }

  @Test
  void shouldCreateBatchTasksFromZipFile() throws Exception {
    String token = registerAndLogin("user" + randomSuffix(), "batch@test.com");
    long sourceFileId = uploadFile(token, "batch.zip", "application/zip", createZipBytes());

    Map<String, Object> createBody = new HashMap<>();
    createBody.put("sourceFileId", sourceFileId);
    createBody.put("targetFormat", "ofd");

    mockMvc.perform(post("/api/tasks")
        .header("Authorization", "Bearer " + token)
        .contentType(MediaType.APPLICATION_JSON)
        .content(objectMapper.writeValueAsString(createBody)))
      .andExpect(status().isOk())
      .andExpect(jsonPath("$.code").value(200))
      .andExpect(jsonPath("$.data.batch").value(true))
      .andExpect(jsonPath("$.data.createdCount").value(2))
      .andExpect(jsonPath("$.data.tasks.length()").value(2));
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

  private long uploadFile(String token, String fileName, String contentType, byte[] content) throws Exception {
    MockMultipartFile file = new MockMultipartFile("file", fileName, contentType, content);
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
    registerBody.put("nickname", "任务用户");
    registerBody.put("email", email);

    mockMvc.perform(post("/api/auth/register")
        .contentType(MediaType.APPLICATION_JSON)
        .content(objectMapper.writeValueAsString(registerBody)))
      .andExpect(status().isOk());

    Map<String, Object> loginBody = new HashMap<>();
    loginBody.put("username", username);
    loginBody.put("password", "123456");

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

  private byte[] createZipBytes() throws Exception {
    ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
    try (ZipOutputStream zipOutputStream = new ZipOutputStream(outputStream)) {
      zipOutputStream.putNextEntry(new ZipEntry("sample.txt"));
      zipOutputStream.write("批量文本任务".getBytes());
      zipOutputStream.closeEntry();

      zipOutputStream.putNextEntry(new ZipEntry("report.pdf"));
      zipOutputStream.write("fake-pdf".getBytes());
      zipOutputStream.closeEntry();
    }
    return outputStream.toByteArray();
  }
}
