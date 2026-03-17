package com.myblog.common.aop;

import java.lang.annotation.*;

@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface SaApiAuth {
    String[] permissions() default {};

    String[] roles() default {};
}
