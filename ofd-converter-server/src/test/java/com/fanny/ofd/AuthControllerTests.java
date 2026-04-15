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
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AuthControllerTests {

  @Autowired
  private MockMvc mockMvc;

  @Autowired
  private ObjectMapper objectMapper;

  @Test
  void shouldRegisterLoginAndQueryCurrentUser() throws Exception {
    String username = "user" + UUID.randomUUID().toString().replace("-", "").substring(0, 8);
    String email = username + "@test.com";

    Map<String, Object> registerBody = new HashMap<>();
    registerBody.put("username", username);
    registerBody.put("password", "123456");
    registerBody.put("nickname", "测试用户");
    registerBody.put("email", email);

    mockMvc.perform(post("/api/auth/register")
        .contentType(MediaType.APPLICATION_JSON)
        .content(objectMapper.writeValueAsString(registerBody)))
      .andExpect(status().isOk())
      .andExpect(jsonPath("$.code").value(200))
      .andExpect(jsonPath("$.message").value("注册成功"));

    Map<String, Object> loginBody = new HashMap<>();
    loginBody.put("username", username);
    loginBody.put("password", "123456");

    MvcResult loginResult = mockMvc.perform(post("/api/auth/login")
        .contentType(MediaType.APPLICATION_JSON)
        .content(objectMapper.writeValueAsString(loginBody)))
      .andExpect(status().isOk())
      .andExpect(jsonPath("$.code").value(200))
      .andExpect(jsonPath("$.data.token").exists())
      .andReturn();

    JsonNode jsonNode = objectMapper.readTree(loginResult.getResponse().getContentAsString());
    String token = jsonNode.path("data").path("token").asText();

    mockMvc.perform(get("/api/auth/me")
        .header("Authorization", "Bearer " + token))
      .andExpect(status().isOk())
      .andExpect(jsonPath("$.code").value(200))
      .andExpect(jsonPath("$.data.username").value(username))
      .andExpect(jsonPath("$.data.role").value("USER"));
  }

  @Test
  void shouldUpdatePassword() throws Exception {
    String username = "user" + UUID.randomUUID().toString().replace("-", "").substring(0, 8);
    String email = username + "@test.com";

    Map<String, Object> registerBody = new HashMap<>();
    registerBody.put("username", username);
    registerBody.put("password", "123456");
    registerBody.put("nickname", "修改密码用户");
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

    String token = objectMapper.readTree(loginResult.getResponse().getContentAsString())
      .path("data").path("token").asText();

    Map<String, Object> passwordBody = new HashMap<>();
    passwordBody.put("oldPassword", "123456");
    passwordBody.put("newPassword", "12345678");
    passwordBody.put("confirmPassword", "12345678");

    mockMvc.perform(put("/api/auth/password")
        .header("Authorization", "Bearer " + token)
        .contentType(MediaType.APPLICATION_JSON)
        .content(objectMapper.writeValueAsString(passwordBody)))
      .andExpect(status().isOk())
      .andExpect(jsonPath("$.code").value(200))
      .andExpect(jsonPath("$.message").value("密码修改成功"));
  }

  @Test
  void shouldUpdateProfile() throws Exception {
    String username = "user" + UUID.randomUUID().toString().replace("-", "").substring(0, 8);
    String email = username + "@test.com";

    Map<String, Object> registerBody = new HashMap<>();
    registerBody.put("username", username);
    registerBody.put("password", "123456");
    registerBody.put("nickname", "原昵称");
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

    String token = objectMapper.readTree(loginResult.getResponse().getContentAsString())
      .path("data").path("token").asText();

    Map<String, Object> profileBody = new HashMap<>();
    profileBody.put("nickname", "新昵称");
    profileBody.put("email", "updated_" + email);

    mockMvc.perform(put("/api/auth/profile")
        .header("Authorization", "Bearer " + token)
        .contentType(MediaType.APPLICATION_JSON)
        .content(objectMapper.writeValueAsString(profileBody)))
      .andExpect(status().isOk())
      .andExpect(jsonPath("$.code").value(200))
      .andExpect(jsonPath("$.message").value("个人信息修改成功"))
      .andExpect(jsonPath("$.data.nickname").value("新昵称"))
      .andExpect(jsonPath("$.data.email").value("updated_" + email));
  }

  @Test
  void shouldReturnUnauthorizedWhenAccessProtectedApiWithoutToken() throws Exception {
    mockMvc.perform(get("/api/auth/me"))
      .andExpect(status().isUnauthorized())
      .andExpect(jsonPath("$.code").value(401));
  }
}
