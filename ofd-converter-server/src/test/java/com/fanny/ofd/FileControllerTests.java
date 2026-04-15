package com.fanny.ofd;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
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
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class FileControllerTests {

  @Autowired
  private MockMvc mockMvc;

  @Autowired
  private ObjectMapper objectMapper;

  @Autowired
  private JdbcTemplate jdbcTemplate;

  @Test
  void shouldUploadListDownloadAndDeleteOwnFile() throws Exception {
    String token = registerAndLogin("user" + randomSuffix(), "user@test.com");

    MockMultipartFile file = new MockMultipartFile(
      "file",
      "sample.txt",
      MediaType.TEXT_PLAIN_VALUE,
      "hello ofd".getBytes()
    );

    MvcResult uploadResult = mockMvc.perform(multipart("/api/files/upload")
        .file(file)
        .header("Authorization", "Bearer " + token))
      .andExpect(status().isOk())
      .andExpect(jsonPath("$.code").value(200))
      .andExpect(jsonPath("$.data.originalFileName").value("sample.txt"))
      .andExpect(jsonPath("$.data.fileExt").value("txt"))
      .andReturn();

    JsonNode uploadJson = objectMapper.readTree(uploadResult.getResponse().getContentAsString());
    long fileId = uploadJson.path("data").path("id").asLong();

    mockMvc.perform(get("/api/files")
        .header("Authorization", "Bearer " + token))
      .andExpect(status().isOk())
      .andExpect(jsonPath("$.code").value(200))
      .andExpect(jsonPath("$.data[0].id").value(fileId));

    mockMvc.perform(get("/api/files")
        .param("fileExt", "txt")
        .header("Authorization", "Bearer " + token))
      .andExpect(status().isOk())
      .andExpect(jsonPath("$.data[0].fileExt").value("txt"));

    mockMvc.perform(get("/api/files/download/{id}", fileId)
        .header("Authorization", "Bearer " + token))
      .andExpect(status().isOk())
      .andExpect(header().string("Content-Disposition", org.hamcrest.Matchers.containsString("sample.txt")))
      .andExpect(content().bytes("hello ofd".getBytes()));

    mockMvc.perform(delete("/api/files/{id}", fileId)
        .header("Authorization", "Bearer " + token))
      .andExpect(status().isOk())
      .andExpect(jsonPath("$.message").value("删除成功"));
  }

  @Test
  void shouldRejectIllegalFileType() throws Exception {
    String token = registerAndLogin("user" + randomSuffix(), "illegal@test.com");

    MockMultipartFile file = new MockMultipartFile(
      "file",
      "virus.exe",
      MediaType.APPLICATION_OCTET_STREAM_VALUE,
      "danger".getBytes()
    );

    mockMvc.perform(multipart("/api/files/upload")
        .file(file)
        .header("Authorization", "Bearer " + token))
      .andExpect(status().isOk())
      .andExpect(jsonPath("$.code").value(400))
      .andExpect(jsonPath("$.message").value(org.hamcrest.Matchers.containsString("不支持的文件类型")));
  }

  @Test
  void adminShouldSeeAllFilesButNormalUserCannotAccessOthersFile() throws Exception {
    String userToken = registerAndLogin("user" + randomSuffix(), "normal@test.com");

    MockMultipartFile file = new MockMultipartFile(
      "file",
      "photo.jpg",
      MediaType.IMAGE_JPEG_VALUE,
      "jpgdata".getBytes()
    );

    MvcResult uploadResult = mockMvc.perform(multipart("/api/files/upload")
        .file(file)
        .header("Authorization", "Bearer " + userToken))
      .andReturn();

    long fileId = objectMapper.readTree(uploadResult.getResponse().getContentAsString())
      .path("data").path("id").asLong();

    String otherUserToken = registerAndLogin("user" + randomSuffix(), "other@test.com");
    mockMvc.perform(get("/api/files/{id}", fileId)
        .header("Authorization", "Bearer " + otherUserToken))
      .andExpect(status().isOk())
      .andExpect(jsonPath("$.code").value(403));

    String adminUsername = "admin" + randomSuffix();
    String adminToken = registerAndLogin(adminUsername, adminUsername + "@test.com");
    jdbcTemplate.update("update `user` set role_code = 'ADMIN' where username = ?", adminUsername);
    adminToken = login(adminUsername, "123456");

    mockMvc.perform(get("/api/files")
        .header("Authorization", "Bearer " + adminToken))
      .andExpect(status().isOk())
      .andExpect(jsonPath("$.data.length()").value(org.hamcrest.Matchers.greaterThanOrEqualTo(1)));
  }

  private String registerAndLogin(String username, String email) throws Exception {
    Map<String, Object> registerBody = new HashMap<>();
    registerBody.put("username", username);
    registerBody.put("password", "123456");
    registerBody.put("nickname", "文件用户");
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
