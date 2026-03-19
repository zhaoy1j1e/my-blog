package com.myblog.controller;

import com.alibaba.fastjson2.JSONObject;
import com.myblog.common.Result;
import com.myblog.dto.RegisterDTO;
import com.myblog.service.RegisterService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class RegisterController {

    @Resource
    private RegisterService registerService;

    @PostMapping("/register")
    public Result<JSONObject> register(@RequestBody RegisterDTO dto) {
        Long id = registerService.register(dto);
        if (id == null || id == -1L) {
            return Result.error("注册失败");
        }
        else if(id > 0L) {
            return Result.success("用户: | " + id + " | 注册成功");
        } else
            return Result.error("未知错误, 注册失败");
    }
}
