package com.myblog.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.stp.StpUtil;
import com.alibaba.fastjson2.JSONObject;
import com.myblog.common.Result;
import com.myblog.mapper.UserMapper;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HomeController {

    @Resource
    private UserMapper userMapper;

    @SaCheckLogin
    @GetMapping("/home")
    public Result<JSONObject> getHome() {
        Long userId = StpUtil.getLoginIdAsLong();
        return new Result<>();
    }
}
