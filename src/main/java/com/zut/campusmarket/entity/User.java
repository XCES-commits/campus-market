package com.zut.campusmarket.entity;


import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("users") //告诉 MyBatis-Plus 这个类对应 users 表；
public class User {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String username;
    @JsonIgnore//可以隐藏敏感内容，避免密码泄露
    private String passwordHash;//对应password_hash
    private String nickname;
    private String avatarUrl;
    private LocalDateTime createdAt;

}

