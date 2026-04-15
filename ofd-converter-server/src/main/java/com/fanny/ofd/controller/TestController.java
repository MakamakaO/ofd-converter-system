package com.fanny.ofd.controller;

import com.fanny.ofd.common.result.Result;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class TestController {

  @GetMapping("/test")
  public Result<String> test() {
    return Result.success("后端启动成功");
  }
}
