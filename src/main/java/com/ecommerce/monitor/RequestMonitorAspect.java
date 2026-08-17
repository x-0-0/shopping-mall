package com.ecommerce.monitor;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

@Aspect
@Component
@Slf4j
public class RequestMonitorAspect {

    @Resource
    private MetricService metricService;

    @Around("execution(* com.ecommerce.controller..*(..))")
    public Object monitorRequest(ProceedingJoinPoint joinPoint) throws Throwable {
        long startTime = System.currentTimeMillis();
        String endpoint = joinPoint.getSignature().getName();

        try {
            Object result = joinPoint.proceed();
            long duration = System.currentTimeMillis() - startTime;
            metricService.recordRequest(endpoint, duration, true);
            return result;
        } catch (Exception e) {
            long duration = System.currentTimeMillis() - startTime;
            metricService.recordRequest(endpoint, duration, false);
            throw e;
        }
    }
}