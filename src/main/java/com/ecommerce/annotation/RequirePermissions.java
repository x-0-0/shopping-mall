package com.ecommerce.annotation;

import java.lang.annotation.*;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RequirePermissions {

    String[] value();

    LogicalMode logicalMode() default LogicalMode.AND;

    enum LogicalMode {
        AND,
        OR
    }
}
