package com.myblog.service.impl;

import com.myblog.dto.RegisterDTO;
import com.myblog.dto.UserDTO;
import com.myblog.entity.User;
import com.myblog.mapper.UserMapper;
import com.myblog.service.RegisterService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Objects;

@Slf4j
@Service
public class RegisterImpl implements RegisterService {

    @Resource
    private UserMapper userMapper;

    @Override
    public Long register(RegisterDTO dto) {
        UserDTO userDTO = new UserDTO();
        userDTO.setUsername(dto.getUsername());
        Long userid = null;
        userid = userMapper.queryIdByName(userDTO);
        if (userid == null) {
            return insertUser(dto);
        } else {
            return -1L;
        }
    }

    private Long insertUser(RegisterDTO dto) {
        User user = new User();
        user.setUsername(dto.getUsername());
        user.setPassword(dto.getPassword());
        if (dto.getInviteCode() == null || Objects.equals(dto.getUsername(), "")) {
            user.setIsAdmin(0);
        }
        else {
            user.setIsAdmin(1);
        }
        Long id = -1L;
        try {
            userMapper.insert(user);
        } catch (Exception e) {
            log.error("用户{}注册失败", user.getUsername());
            throw new RuntimeException(e);
        } finally {
            UserDTO userDTO = new UserDTO();
            userDTO.setUsername(user.getUsername());
            id = userMapper.queryIdByName(userDTO);
        }
        return id;
    }

}
