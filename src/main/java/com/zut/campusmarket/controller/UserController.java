package com.zut.campusmarket.controller;

import com.zut.campusmarket.common.BusinessException;
import com.zut.campusmarket.common.Result;
import com.zut.campusmarket.entity.User;
import com.zut.campusmarket.interceptor.AuthInterceptor;
import com.zut.campusmarket.mapper.UserMapper;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestAttribute;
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
    public Result<Long> count() {
        return Result.ok(userMapper.selectCount(null));
    }

    @GetMapping("/{id}")
    public Result<User> getById(@PathVariable Long id) {
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException(404, "用户不存在");
        }
        return Result.ok(user);
    }

    /**
     * 当前登录用户。userId 由 AuthInterceptor 校验 token 后放进 request。
     */
    @GetMapping("/me")
    public Result<User> me(@RequestAttribute(AuthInterceptor.ATTR_USER_ID) Long userId) {
        return Result.ok(userMapper.selectById(userId));
    }
}
