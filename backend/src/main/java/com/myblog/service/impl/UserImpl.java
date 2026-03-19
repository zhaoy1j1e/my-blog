package com.myblog.service.impl;

import com.myblog.common.utils.PasswordUtil;
import com.myblog.dto.UserDTO;
import com.myblog.entity.User;
import com.myblog.exception.LoginException;
import com.myblog.mapper.UserMapper;
import com.myblog.service.UserService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Objects;

@Slf4j
@Service
public class UserImpl implements UserService {

    @Resource
    private UserMapper userMapper;

    @Override
    public Long Login(String username, String password) {
        UserDTO userDTO = new UserDTO();
        userDTO.setUsername(username);
        Long userId = null;
        userId = userMapper.queryIdByName(userDTO);
        if (userId == null) {
            try {
                throw new LoginException("用户不存在", 301);
            } catch (LoginException e) {
                log.error("用户{}不存在", username);
                return -1L;
            }
        } else {
            if (verifyPassword(userId, password)) {
                return userId;
            }
            else {
                try {
                    throw new LoginException("密码错误", 302);
                } catch (LoginException e) {
                    log.error("用户{}: 密码错误", username);
                    return -2L;
                }
            }
        }
    }

    private boolean verifyPassword(Long id, String password) {
        User user = userMapper.selectById(id);
        return Objects.equals(user.getPassword(), password);
    }
}
