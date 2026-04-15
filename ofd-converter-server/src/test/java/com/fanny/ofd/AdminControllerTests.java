package com.fanny.ofd;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Timestamp;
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

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AdminControllerTests {

  @Autowired
  private MockMvc mockMvc;

  @Autowired
  private ObjectMapper objectMapper;

  @Autowired
  private JdbcTemplate jdbcTemplate;

  private String adminToken;
  private String userToken;
  private Long managedUserId;
  private Long fileId;
  private Long taskId;
  private Long configId;

  @BeforeEach
  void setUp() throws Exception {
    jdbcTemplate.update("delete from `sys_log`");
    jdbcTemplate.update("delete from `cleanup_execution_log`");
    jdbcTemplate.update("delete from `convert_task`");
    jdbcTemplate.update("delete from `file_info`");
    jdbcTemplate.update("delete from `sys_config` where config_key like 'admin.test.%'");

    String adminUsername = "admin" + randomSuffix();
    registerAndLogin(adminUsername, adminUsername + "@test.com");
    jdbcTemplate.update("update `user` set role_code = 'ADMIN' where username = ?", adminUsername);
    adminToken = login(adminUsername, "123456");

    String userUsername = "user" + randomSuffix();
    userToken = registerAndLogin(userUsername, userUsername + "@test.com");
    managedUserId = jdbcTemplate.queryForObject("select id from `user` where username = ?", Long.class, userUsername);

    jdbcTemplate.update(
      """
        insert into `file_info` (
          user_id, original_file_name, stored_file_name, file_ext, mime_type, file_size, file_path,
          file_status, deleted, created_time, updated_time
        ) values (?, ?, ?, ?, ?, ?, ?, 'ACTIVE', 0, ?, ?)
        """,
      managedUserId,
      "admin-file.pdf",
      "admin-file-001.pdf",
      "pdf",
      "application/pdf",
      12345L,
      "/tmp/admin-file.pdf",
      Timestamp.valueOf(LocalDateTime.now()),
      Timestamp.valueOf(LocalDateTime.now())
    );
    fileId = jdbcTemplate.queryForObject("select max(id) from `file_info`", Long.class);

    jdbcTemplate.update(
      """
        insert into `convert_task` (
          task_no, user_id, source_file_id, result_file_id, source_format, target_format, task_status,
          fail_reason, result_file_path, submit_time, start_time, finish_time, duration_ms, deleted, created_time, updated_time
        ) values (?, ?, ?, null, ?, ?, ?, ?, ?, ?, ?, ?, ?, 0, ?, ?)
        """,
      "TASK" + randomSuffix().toUpperCase(),
      managedUserId,
      fileId,
      "pdf",
      "ofd",
      "FAILED",
      "模拟失败原因",
      "",
      Timestamp.valueOf(LocalDateTime.now()),
      Timestamp.valueOf(LocalDateTime.now()),
      Timestamp.valueOf(LocalDateTime.now()),
      10L,
      Timestamp.valueOf(LocalDateTime.now()),
      Timestamp.valueOf(LocalDateTime.now())
    );
    taskId = jdbcTemplate.queryForObject("select max(id) from `convert_task`", Long.class);

    jdbcTemplate.update(
      """
        insert into `sys_log` (
          user_id, module, operation, method, request_uri, username, ip,
          status, message, duration_ms, create_time
        ) values (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
        """,
      managedUserId,
      "CUSTOM",
      "ADMIN_QUERY",
      "GET",
      "/seed",
      "seed-user",
      "127.0.0.1",
      "SUCCESS",
      "",
      1L,
      Timestamp.valueOf(LocalDateTime.now())
    );

    jdbcTemplate.update(
      """
        insert into `sys_config` (
          config_key, config_name, config_value, config_type, remark, enabled, create_time, update_time
        ) values (?, ?, ?, ?, ?, ?, ?, ?)
        """,
      "admin.test.config",
      "管理员测试配置",
      "old-value",
      "STRING",
      "测试配置",
      1,
      Timestamp.valueOf(LocalDateTime.now()),
      Timestamp.valueOf(LocalDateTime.now())
    );
    configId = jdbcTemplate.queryForObject("select id from `sys_config` where config_key = 'admin.test.config'", Long.class);
  }

  @Test
  void shouldManageUsers() throws Exception {
    mockMvc.perform(get("/api/admin/users")
        .header("Authorization", "Bearer " + adminToken)
        .param("keyword", "user")
        .param("pageNum", "1")
        .param("pageSize", "10"))
      .andExpect(status().isOk())
      .andExpect(jsonPath("$.code").value(200))
      .andExpect(jsonPath("$.data.total").value(org.hamcrest.Matchers.greaterThanOrEqualTo(1)));

    Map<String, Object> body = new HashMap<>();
    body.put("status", "DISABLED");
    mockMvc.perform(put("/api/admin/users/{id}/status", managedUserId)
        .header("Authorization", "Bearer " + adminToken)
        .contentType(MediaType.APPLICATION_JSON)
        .content(objectMapper.writeValueAsString(body)))
      .andExpect(status().isOk())
      .andExpect(jsonPath("$.code").value(200));

    mockMvc.perform(post("/api/auth/login")
        .contentType(MediaType.APPLICATION_JSON)
        .content(objectMapper.writeValueAsString(Map.of("username",
          jdbcTemplate.queryForObject("select username from `user` where id = ?", String.class, managedUserId),
          "password", "123456"))))
      .andExpect(status().isOk())
      .andExpect(jsonPath("$.code").value(403));

    mockMvc.perform(delete("/api/admin/users/{id}", managedUserId)
        .header("Authorization", "Bearer " + adminToken))
      .andExpect(status().isOk())
      .andExpect(jsonPath("$.code").value(200));
  }

  @Test
  void shouldManageFilesTasksLogsAndConfigs() throws Exception {
    mockMvc.perform(get("/api/admin/files")
        .header("Authorization", "Bearer " + adminToken)
        .param("fileExt", "pdf"))
      .andExpect(status().isOk())
      .andExpect(jsonPath("$.code").value(200))
      .andExpect(jsonPath("$.data.list[0].id").value(fileId));

    mockMvc.perform(get("/api/admin/tasks")
        .header("Authorization", "Bearer " + adminToken)
        .param("taskStatus", "FAILED"))
      .andExpect(status().isOk())
      .andExpect(jsonPath("$.code").value(200))
      .andExpect(jsonPath("$.data.list[0].id").value(taskId))
      .andExpect(jsonPath("$.data.list[0].failReason").value("模拟失败原因"));

    mockMvc.perform(get("/api/admin/logs")
        .header("Authorization", "Bearer " + adminToken)
        .param("module", "CUSTOM"))
      .andExpect(status().isOk())
      .andExpect(jsonPath("$.code").value(200))
      .andExpect(jsonPath("$.data.total").value(1));

    mockMvc.perform(get("/api/admin/logs/stats")
        .header("Authorization", "Bearer " + adminToken)
        .param("operation", "ADMIN_QUERY"))
      .andExpect(status().isOk())
      .andExpect(jsonPath("$.code").value(200))
      .andExpect(jsonPath("$.data.totalCount").value(org.hamcrest.Matchers.greaterThanOrEqualTo(1)))
      .andExpect(jsonPath("$.data.successCount").value(org.hamcrest.Matchers.greaterThanOrEqualTo(1)))
      .andExpect(jsonPath("$.data.items[0].operation").value("ADMIN_QUERY"));

    mockMvc.perform(get("/api/admin/configs")
        .header("Authorization", "Bearer " + adminToken)
        .param("keyword", "admin.test.config"))
      .andExpect(status().isOk())
      .andExpect(jsonPath("$.code").value(200))
      .andExpect(jsonPath("$.data.list[0].id").value(configId));

    Map<String, Object> configBody = new HashMap<>();
    configBody.put("configValue", "new-value");
    configBody.put("remark", "已更新");
    configBody.put("enabled", 1);
    mockMvc.perform(put("/api/admin/configs/{id}", configId)
        .header("Authorization", "Bearer " + adminToken)
        .contentType(MediaType.APPLICATION_JSON)
        .content(objectMapper.writeValueAsString(configBody)))
      .andExpect(status().isOk())
      .andExpect(jsonPath("$.code").value(200));

    mockMvc.perform(delete("/api/admin/files/{id}", fileId)
        .header("Authorization", "Bearer " + adminToken))
      .andExpect(status().isOk())
      .andExpect(jsonPath("$.code").value(200));
  }

  @Test
  void shouldExecuteCleanupAndQueryCleanupLogs() throws Exception {
    Path expiredFile = Files.createTempFile("admin-cleanup-", ".txt");
    Files.writeString(expiredFile, "expired cleanup data");
    LocalDateTime oldTime = LocalDateTime.now().minusDays(40);

    jdbcTemplate.update("update `sys_config` set config_value = '30' where config_key = 'data.retention.days'");

    jdbcTemplate.update(
      """
        insert into `file_info` (
          user_id, original_file_name, stored_file_name, file_ext, mime_type, file_size, file_path,
          file_status, deleted, created_time, updated_time
        ) values (?, ?, ?, ?, ?, ?, ?, 'ACTIVE', 0, ?, ?)
        """,
      managedUserId,
      "cleanup-old.txt",
      "cleanup-old.txt",
      "txt",
      "text/plain",
      20L,
      expiredFile.toString(),
      Timestamp.valueOf(oldTime),
      Timestamp.valueOf(oldTime)
    );
    Long expiredFileId = jdbcTemplate.queryForObject("select max(id) from `file_info`", Long.class);

    jdbcTemplate.update(
      """
        insert into `convert_record` (
          task_id, task_no, user_id, source_file_id, result_file_id, file_name, source_format, target_format,
          task_status, download_link, source_file_size, result_file_size, fail_reason, converted_time, expire_time,
          deleted, created_time, updated_time
        ) values (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 0, ?, ?)
        """,
      9001L, "TASK-CLEANUP-" + randomSuffix().toUpperCase(), managedUserId, expiredFileId, null, "cleanup-old.txt",
      "txt", "ofd", "SUCCESS", "", 20L, 0L, "", Timestamp.valueOf(oldTime), Timestamp.valueOf(LocalDateTime.now().minusDays(31)),
      Timestamp.valueOf(oldTime), Timestamp.valueOf(oldTime)
    );

    mockMvc.perform(post("/api/admin/cleanup/execute")
        .header("Authorization", "Bearer " + adminToken))
      .andExpect(status().isOk())
      .andExpect(jsonPath("$.code").value(200))
      .andExpect(jsonPath("$.data.triggerType").value("MANUAL"))
      .andExpect(jsonPath("$.data.cleanedFileCount").value(org.hamcrest.Matchers.greaterThanOrEqualTo(1)))
      .andExpect(jsonPath("$.data.cleanedRecordCount").value(org.hamcrest.Matchers.greaterThanOrEqualTo(1)));

    mockMvc.perform(get("/api/admin/cleanup/logs")
        .header("Authorization", "Bearer " + adminToken)
        .param("triggerType", "MANUAL"))
      .andExpect(status().isOk())
      .andExpect(jsonPath("$.code").value(200))
      .andExpect(jsonPath("$.data.total").value(org.hamcrest.Matchers.greaterThanOrEqualTo(1)))
      .andExpect(jsonPath("$.data.list[0].triggerType").value("MANUAL"));

    Integer deleted = jdbcTemplate.queryForObject("select deleted from `file_info` where id = ?", Integer.class, expiredFileId);
    org.junit.jupiter.api.Assertions.assertEquals(1, deleted);
  }

  @Test
  void shouldForbidNonAdminAccess() throws Exception {
    mockMvc.perform(get("/api/admin/users")
        .header("Authorization", "Bearer " + userToken))
      .andExpect(status().isForbidden())
      .andExpect(jsonPath("$.code").value(403));
  }

  private String registerAndLogin(String username, String email) throws Exception {
    Map<String, Object> registerBody = new HashMap<>();
    registerBody.put("username", username);
    registerBody.put("password", "123456");
    registerBody.put("nickname", "管理员测试用户");
    registerBody.put("email", email);

    mockMvc.perform(post("/api/auth/register")
        .contentType(MediaType.APPLICATION_JSON)
        .content(objectMapper.writeValueAsString(registerBody)))
      .andExpect(status().isOk());

    return login(username, "123456");
  }

  private String login(String username, String password) throws Exception {
    MvcResult result = mockMvc.perform(post("/api/auth/login")
        .contentType(MediaType.APPLICATION_JSON)
        .content(objectMapper.writeValueAsString(Map.of("username", username, "password", password))))
      .andExpect(status().isOk())
      .andReturn();
    return objectMapper.readTree(result.getResponse().getContentAsString()).path("data").path("token").asText();
  }

  private String randomSuffix() {
    return UUID.randomUUID().toString().replace("-", "").substring(0, 8);
  }
}
