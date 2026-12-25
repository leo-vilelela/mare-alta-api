package com.marealta.api.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

  @GetMapping("/verify")
  public Map<String, Boolean> verify() {
    return Map.of("ok", true);
  }
}
