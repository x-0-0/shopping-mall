package com.ecommerce.annotation;

import java.lang.annotation.*;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RateLimit {

    String key() default "";

    int limit() default 10;

    int windowSeconds() default 60;

    RateType rateType() default RateType.DEFAULT;

    String message() default "请求过于频繁，请稍后再试";

    enum RateType {
        DEFAULT,
        IP,
        USER
    }
}
