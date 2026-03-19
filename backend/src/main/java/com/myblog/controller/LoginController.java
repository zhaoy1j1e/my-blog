package com.myblog.controller;

import com.alibaba.fastjson2.JSONObject;
import com.myblog.common.Result;
import com.myblog.common.utils.SaTokenUtil;
import com.myblog.dto.UserDTO;
import com.myblog.service.UserService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class LoginController {

    @Resource
    private UserService userService;

    @PostMapping("/login")
    public Result<JSONObject> Login(@RequestBody UserDTO userDTO) {
        String username = userDTO.getUsername();
        String password = userDTO.getPassword();
        Long id = userService.Login(username, password);
        if (id == -1L) {
            return new Result<>(301, "用户名不存在");
        } else if (id == -2L) {
            return new Result<>(302, "密码错误");
        }
        String token = SaTokenUtil.generateToken(id);
        JSONObject rs = new JSONObject();
        rs.put("token", token);
        rs.put("ID", id);
        return new Result<>(200, "登录成功", rs);
    }

    @GetMapping("/logout")
    public Result<Void> Logout() {
        SaTokenUtil.logout();
        return Result.success("登出成功");
    }
}
