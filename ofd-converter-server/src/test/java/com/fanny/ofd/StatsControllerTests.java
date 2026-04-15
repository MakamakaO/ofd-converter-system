package com.fanny.ofd;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class StatsControllerTests {

  @Autowired
  private MockMvc mockMvc;

  @Autowired
  private ObjectMapper objectMapper;

  @Autowired
  private JdbcTemplate jdbcTemplate;

  private Long userId;
  private Long adminId;
  private String userToken;
  private String adminToken;

  @BeforeEach
  void setUp() throws Exception {
    jdbcTemplate.update("delete from `convert_record`");

    String username = "statsuser" + randomSuffix();
    userToken = registerAndLogin(username, username + "@test.com");
    userId = jdbcTemplate.queryForObject("select id from `user` where username = ?", Long.class, username);

    String adminUsername = "statsadmin" + randomSuffix();
    registerAndLogin(adminUsername, adminUsername + "@test.com");
    jdbcTemplate.update("update `user` set role_code = 'ADMIN' where username = ?", adminUsername);
    adminId = jdbcTemplate.queryForObject("select id from `user` where username = ?", Long.class, adminUsername);
    adminToken = login(adminUsername, "123456");

    insertRecord(userId, "ofd", "pdf", "SUCCESS", 100L, 90L, LocalDate.now().atTime(10, 0));
    insertRecord(userId, "ofd", "txt", "FAILED", 200L, 0L, LocalDate.now().minusDays(1).atTime(11, 0));
    insertRecord(userId, "pdf", "ofd", "SUCCESS", 300L, 280L, LocalDate.now().minusDays(5).atTime(12, 0));
    insertRecord(adminId, "docx", "ofd", "SUCCESS", 400L, 390L, LocalDate.now().minusDays(2).atTime(9, 0));
  }

  @Test
  void shouldReturnUserOverview() throws Exception {
    mockMvc.perform(get("/api/stats/user/overview")
        .header("Authorization", "Bearer " + userToken))
      .andExpect(status().isOk())
      .andExpect(jsonPath("$.code").value(200))
      .andExpect(jsonPath("$.data.totalCount").value(3))
      .andExpect(jsonPath("$.data.successCount").value(2))
      .andExpect(jsonPath("$.data.failedCount").value(1))
      .andExpect(jsonPath("$.data.successRate").value(66.67))
      .andExpect(jsonPath("$.data.totalSourceFileSize").value(600))
      .andExpect(jsonPath("$.data.totalResultFileSize").value(370));
  }

  @Test
  void shouldReturnUserTrendForSevenDays() throws Exception {
    mockMvc.perform(get("/api/stats/user/trend")
        .header("Authorization", "Bearer " + userToken)
        .param("days", "7"))
      .andExpect(status().isOk())
      .andExpect(jsonPath("$.code").value(200))
      .andExpect(jsonPath("$.data.days").value(7))
      .andExpect(jsonPath("$.data.dates.length()").value(7))
      .andExpect(jsonPath("$.data.totalCounts.length()").value(7))
      .andExpect(jsonPath("$.data.successCounts.length()").value(7))
      .andExpect(jsonPath("$.data.failedCounts.length()").value(7));
  }

  @Test
  void shouldReturnAdminOverviewAndDistributionAndTrend() throws Exception {
    mockMvc.perform(get("/api/admin/stats/overview")
        .header("Authorization", "Bearer " + adminToken))
      .andExpect(status().isOk())
      .andExpect(jsonPath("$.code").value(200))
      .andExpect(jsonPath("$.data.totalCount").value(4))
      .andExpect(jsonPath("$.data.successCount").value(3))
      .andExpect(jsonPath("$.data.failedCount").value(1))
      .andExpect(jsonPath("$.data.successRate").value(75.0));

    mockMvc.perform(get("/api/admin/stats/format-distribution")
        .header("Authorization", "Bearer " + adminToken))
      .andExpect(status().isOk())
      .andExpect(jsonPath("$.code").value(200))
      .andExpect(jsonPath("$.data.items.length()").value(4))
      .andExpect(jsonPath("$.data.labels.length()").value(4))
      .andExpect(jsonPath("$.data.totalCounts.length()").value(4));

    mockMvc.perform(get("/api/admin/stats/trend")
        .header("Authorization", "Bearer " + adminToken)
        .param("days", "30"))
      .andExpect(status().isOk())
      .andExpect(jsonPath("$.code").value(200))
      .andExpect(jsonPath("$.data.days").value(30))
      .andExpect(jsonPath("$.data.dates.length()").value(30));
  }

  @Test
  void shouldRejectUserAccessAdminStats() throws Exception {
    mockMvc.perform(get("/api/admin/stats/overview")
        .header("Authorization", "Bearer " + userToken))
      .andExpect(status().isForbidden())
      .andExpect(jsonPath("$.code").value(403));
  }

  private void insertRecord(
    Long targetUserId,
    String sourceFormat,
    String targetFormat,
    String taskStatus,
    Long sourceFileSize,
    Long resultFileSize,
    LocalDateTime convertedTime
  ) {
    jdbcTemplate.update(
      """
        insert into `convert_record` (
          task_id, task_no, user_id, source_file_id, result_file_id, file_name, source_format, target_format,
          task_status, download_link, source_file_size, result_file_size, fail_reason, converted_time, expire_time,
          deleted, created_time, updated_time
        ) values (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 0, ?, ?)
        """,
      System.nanoTime(),
      "TASK" + UUID.randomUUID().toString().replace("-", "").substring(0, 12).toUpperCase(),
      targetUserId,
      1L,
      "SUCCESS".equals(taskStatus) ? 2L : null,
      sourceFormat + "-sample." + sourceFormat,
      sourceFormat,
      targetFormat,
      taskStatus,
      "SUCCESS".equals(taskStatus) ? "/api/files/download/2" : "",
      sourceFileSize,
      resultFileSize,
      "FAILED".equals(taskStatus) ? "转换失败" : "",
      Timestamp.valueOf(convertedTime),
      Timestamp.valueOf(convertedTime.plusDays(30)),
      Timestamp.valueOf(convertedTime),
      Timestamp.valueOf(convertedTime)
    );
  }

  private String registerAndLogin(String username, String email) throws Exception {
    Map<String, Object> registerBody = new HashMap<>();
    registerBody.put("username", username);
    registerBody.put("password", "123456");
    registerBody.put("nickname", "统计用户");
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
