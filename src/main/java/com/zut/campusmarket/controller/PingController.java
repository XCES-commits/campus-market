package com.zut.campusmarket.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 第一个接口：验证项目跑起来了。
 * 浏览器访问 http://localhost:8080/api/ping
 */
@RestController
@RequestMapping("/api")
public class PingController {

    @GetMapping("/ping")
    public Map<String, Object> ping() {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("msg", "pong");
        result.put("time", LocalDateTime.now().toString());
        return result;
    }
}
