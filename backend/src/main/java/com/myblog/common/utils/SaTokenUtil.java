package com.myblog.common.utils;

import cn.dev33.satoken.stp.StpUtil;
import cn.dev33.satoken.util.SaFoxUtil;

public class SaTokenUtil {

    public static String generateWsToken(Long userId) {
        StpUtil.login(userId);
        String token = StpUtil.getTokenValue();
        // 给token打标签，ws专用
        StpUtil.getTokenSession().set("ws_token", true);
        return token;
    }

    public static String generateToken(Long userId) {
        StpUtil.login(userId);
        return StpUtil.getTokenValue();
    }

    public static void invalidWsToken(String token) {
        if (SaFoxUtil.isNotEmpty(token)) {
            StpUtil.logoutByTokenValue(token);
        }
    }

    public static void logout() {
        StpUtil.logout();
    }

}
