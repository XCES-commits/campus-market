package com.zut.campusmarket.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zut.campusmarket.common.BusinessException;
import com.zut.campusmarket.dto.LoginRequest;
import com.zut.campusmarket.dto.LoginResponse;
import com.zut.campusmarket.dto.RegisterRequest;
import com.zut.campusmarket.entity.User;
import com.zut.campusmarket.mapper.UserMapper;
import com.zut.campusmarket.util.JwtUtil;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public UserService(UserMapper userMapper, PasswordEncoder passwordEncoder, JwtUtil jwtUtil) {
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    public User register(RegisterRequest req) {
        // 1. 用户名查重
        Long count = userMapper.selectCount(
                new LambdaQueryWrapper<User>().eq(User::getUsername, req.getUsername())
        );
        if (count > 0) {
            throw new BusinessException(409, "用户名已存在");
        }

        // 2. 组装实体，密码加密后存库
        User user = new User();
        user.setUsername(req.getUsername());
        user.setPasswordHash(passwordEncoder.encode(req.getPassword()));
        user.setNickname(req.getNickname() == null || req.getNickname().isBlank()
                ? req.getUsername()
                : req.getNickname());

        // 3. 插入数据库（insert 后 id 会自动回填到 user 对象里）
        userMapper.insert(user);

        return user;
    }

    public LoginResponse login(LoginRequest req) {
        User user = userMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getUsername, req.getUsername())
        );

        // 用户不存在和密码错误返回同一句话，避免被人枚举用户名
        if (user == null || !passwordEncoder.matches(req.getPassword(), user.getPasswordHash())) {
            throw new BusinessException(401, "用户名或密码错误");
        }

        String token = jwtUtil.generateToken(user.getId(), user.getUsername());
        return new LoginResponse(token, user);
    }
}
