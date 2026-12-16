package com.zut.campusmarket.controller;


import com.zut.campusmarket.mapper.UserMapper;
import com.zut.campusmarket.entity.User;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
public class UserController {
    private final UserMapper userMapper;
    public UserController(UserMapper userMapper) {
        this.userMapper = userMapper;
    }
    @GetMapping("/count")
    public Long count() {
        return userMapper.selectCount(null);
    }
    @GetMapping("/{id}")
    public User getById(@PathVariable Long id) {
        return userMapper.selectById(id);
    }
}
