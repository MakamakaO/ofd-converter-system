package com.fanny.ofd;

import com.fanny.ofd.task.ExpiredDataCleanupTask;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.Comparator;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@ActiveProfiles("test")
class ExpiredDataCleanupTaskTests {

  @Autowired
  private ExpiredDataCleanupTask expiredDataCleanupTask;

  @Autowired
  private JdbcTemplate jdbcTemplate;

  private Path cleanupRoot;

  @BeforeEach
  void setUp() throws IOException {
    jdbcTemplate.update("delete from `sys_log`");
    jdbcTemplate.update("delete from `convert_record`");
    jdbcTemplate.update("delete from `file_info`");
    jdbcTemplate.update("update `sys_config` set config_value = '30', enabled = 1 where config_key = 'data.retention.days'");
    cleanupRoot = Files.createTempDirectory("ofd-cleanup-tests-");
  }

  @AfterEach
  void tearDown() throws IOException {
    if (cleanupRoot != null && Files.exists(cleanupRoot)) {
      try (var paths = Files.walk(cleanupRoot)) {
        paths.sorted(Comparator.reverseOrder())
          .forEach(path -> {
            try {
              Files.deleteIfExists(path);
            } catch (IOException ignored) {
            }
          });
      }
    }
  }

  @Test
  void shouldCleanupExpiredFilesAndRecordsUsingConfiguredRetentionDays() throws Exception {
    jdbcTemplate.update("update `sys_config` set config_value = '10' where config_key = 'data.retention.days'");

    Path expiredFile = Files.writeString(cleanupRoot.resolve("expired.txt"), "expired");
    Path activeFile = Files.writeString(cleanupRoot.resolve("active.txt"), "active");

    LocalDateTime oldTime = LocalDateTime.now().minusDays(15);
    LocalDateTime freshTime = LocalDateTime.now().minusDays(3);

    jdbcTemplate.update(
      """
        insert into `file_info` (
          user_id, original_file_name, stored_file_name, file_ext, mime_type, file_size, file_path,
          file_status, deleted, created_time, updated_time
        ) values (?, ?, ?, ?, ?, ?, ?, ?, 0, ?, ?)
      """,
      1L, "expired.txt", "expired.txt", "txt", "text/plain", 7L, expiredFile.toString(), "ACTIVE", oldTime, oldTime
    );
    Long expiredFileId = jdbcTemplate.queryForObject("select max(id) from `file_info`", Long.class);

    jdbcTemplate.update(
      """
        insert into `file_info` (
          user_id, original_file_name, stored_file_name, file_ext, mime_type, file_size, file_path,
          file_status, deleted, created_time, updated_time
        ) values (?, ?, ?, ?, ?, ?, ?, ?, 0, ?, ?)
      """,
      1L, "active.txt", "active.txt", "txt", "text/plain", 6L, activeFile.toString(), "ACTIVE", freshTime, freshTime
    );
    Long activeFileId = jdbcTemplate.queryForObject("select max(id) from `file_info`", Long.class);

    jdbcTemplate.update(
      """
        insert into `convert_record` (
          task_id, task_no, user_id, source_file_id, result_file_id, file_name, source_format, target_format,
          task_status, download_link, source_file_size, result_file_size, fail_reason, converted_time, expire_time,
          deleted, created_time, updated_time
        ) values (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 0, ?, ?)
      """,
      1001L, "TASK-EXPIRED", 1L, expiredFileId, null, "expired.txt", "txt", "ofd",
      "SUCCESS", "", 7L, 0L, "", oldTime, LocalDateTime.now().minusDays(11), oldTime, oldTime
    );
    Long expiredRecordId = jdbcTemplate.queryForObject("select max(id) from `convert_record`", Long.class);

    jdbcTemplate.update(
      """
        insert into `convert_record` (
          task_id, task_no, user_id, source_file_id, result_file_id, file_name, source_format, target_format,
          task_status, download_link, source_file_size, result_file_size, fail_reason, converted_time, expire_time,
          deleted, created_time, updated_time
        ) values (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 0, ?, ?)
      """,
      1002L, "TASK-ACTIVE", 1L, activeFileId, null, "active.txt", "txt", "ofd",
      "SUCCESS", "", 6L, 0L, "", freshTime, LocalDateTime.now().plusDays(10), freshTime, freshTime
    );
    Long activeRecordId = jdbcTemplate.queryForObject("select max(id) from `convert_record`", Long.class);

    ExpiredDataCleanupTask.CleanupSummary summary = expiredDataCleanupTask.cleanupExpiredData();

    assertEquals(10, summary.retentionDays());
    assertEquals(1, summary.cleanedFileCount());
    assertEquals(1, summary.cleanedRecordCount());
    assertEquals(0, summary.failedFileCount());

    Integer expiredFileDeleted = jdbcTemplate.queryForObject("select deleted from `file_info` where id = ?", Integer.class, expiredFileId);
    Integer activeFileDeleted = jdbcTemplate.queryForObject("select deleted from `file_info` where id = ?", Integer.class, activeFileId);
    Integer expiredRecordDeleted = jdbcTemplate.queryForObject("select deleted from `convert_record` where id = ?", Integer.class, expiredRecordId);
    Integer activeRecordDeleted = jdbcTemplate.queryForObject("select deleted from `convert_record` where id = ?", Integer.class, activeRecordId);

    assertEquals(1, expiredFileDeleted);
    assertEquals(0, activeFileDeleted);
    assertEquals(1, expiredRecordDeleted);
    assertEquals(0, activeRecordDeleted);
    assertFalse(Files.exists(expiredFile));
    assertTrue(Files.exists(activeFile));

    Long summaryLogCount = jdbcTemplate.queryForObject(
      "select count(1) from `sys_log` where operation = 'CLEANUP_SUMMARY'",
      Long.class
    );
    assertTrue(summaryLogCount != null && summaryLogCount > 0);
  }

  @Test
  void shouldKeepDatabaseRecordWhenPhysicalDeletionFails() throws Exception {
    jdbcTemplate.update("update `sys_config` set config_value = '1' where config_key = 'data.retention.days'");

    Path directory = Files.createDirectory(cleanupRoot.resolve("non-empty-dir"));
    Files.writeString(directory.resolve("child.txt"), "child");
    LocalDateTime oldTime = LocalDateTime.now().minusDays(5);

    jdbcTemplate.update(
      """
        insert into `file_info` (
          user_id, original_file_name, stored_file_name, file_ext, mime_type, file_size, file_path,
          file_status, deleted, created_time, updated_time
        ) values (?, ?, ?, ?, ?, ?, ?, ?, 0, ?, ?)
      """,
      1L, "non-empty-dir", "non-empty-dir", "zip", "application/zip", 0L, directory.toString(), "ACTIVE", oldTime, oldTime
    );
    Long fileId = jdbcTemplate.queryForObject("select max(id) from `file_info`", Long.class);

    ExpiredDataCleanupTask.CleanupSummary summary = expiredDataCleanupTask.cleanupExpiredData();

    assertEquals(1, summary.retentionDays());
    assertEquals(0, summary.cleanedFileCount());
    assertEquals(1, summary.failedFileCount());

    Integer deleted = jdbcTemplate.queryForObject("select deleted from `file_info` where id = ?", Integer.class, fileId);
    assertEquals(0, deleted);

    Long failedLogCount = jdbcTemplate.queryForObject(
      "select count(1) from `sys_log` where operation = 'CLEANUP_FILE_FAILED' and status = 'FAILED'",
      Long.class
    );
    assertTrue(failedLogCount != null && failedLogCount > 0);
    assertTrue(Files.exists(directory));
  }
}
