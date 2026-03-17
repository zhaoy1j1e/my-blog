package com.myblog.common.aop.aspect;

import cn.dev33.satoken.exception.NotLoginException;
import cn.dev33.satoken.stp.StpUtil;
import com.myblog.common.aop.SaWsAuth;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServletServerHttpRequest;
import org.springframework.stereotype.Component;

import java.util.Map;

@Aspect
@Component
public class SaTokenAuthAspect {

    @Pointcut("@annotation(com.myblog.common.aop.SaWsAuth)")
    public void wsAuthPointcut() {
    }

    @Around("wsAuthPointcut()")
    public Object aroundWsAuth(ProceedingJoinPoint joinPoint) throws Throwable {
        Object[] args = joinPoint.getArgs();
        ServerHttpRequest request = (ServerHttpRequest) args[0];
        Map<String, Object> attributes = (Map<String, Object>) args[3];
        ServletServerHttpRequest serverHttpRequest = (ServletServerHttpRequest) request;
        String token = serverHttpRequest.getServletRequest().getParameter("token");

        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        SaWsAuth annotation = signature.getMethod().getAnnotation(SaWsAuth.class);

        try {
            StpUtil.checkLogin();
            if (annotation.checkTag()) {
                int isWsToken = StpUtil.getTokenSessionByToken(token).getInt("ws_token");
                if (isWsToken == 0) {
                    throw new NotLoginException("Token非ws专用", "", "");
                }
            }
            Long userId = Long.parseLong(StpUtil.getLoginIdByToken(token).toString());
            attributes.put("userId", userId);
            attributes.put("token", token);

            return joinPoint.proceed();

        } catch (NotLoginException e) {
            args[1].getClass().getMethod("setStatusCode", HttpStatus.class)
                    .invoke(args[1], HttpStatus.FORBIDDEN);
            return false;
        }
    }
}


















