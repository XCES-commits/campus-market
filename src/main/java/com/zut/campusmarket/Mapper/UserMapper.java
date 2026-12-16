package com.zut.campusmarket.Mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zut.campusmarket.entity.User;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserMapper extends BaseMapper<User> {
}
