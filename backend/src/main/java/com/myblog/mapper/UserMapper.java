package com.myblog.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.myblog.dto.UserDTO;
import com.myblog.entity.User;

public interface UserMapper extends BaseMapper<User> {

    Long queryIdByName(UserDTO dto);

}
