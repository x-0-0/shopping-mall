package com.ecommerce.annotation;

import java.lang.annotation.*;
import java.util.concurrent.TimeUnit;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface CacheResult {

    String key();

    long expire() default 3600;

    TimeUnit timeUnit() default TimeUnit.SECONDS;

    boolean randomExpire() default true;

    long maxRandom() default 300;

    boolean cacheNull() default true;
}
