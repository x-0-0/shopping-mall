package com.ecommerce.aspect;

import com.alibaba.fastjson2.JSON;
import com.ecommerce.annotation.OperationLog;
import com.ecommerce.context.UserContext;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;
import java.time.LocalDateTime;

@Slf4j
@Aspect
@Component
public class OperationLogAspect {

    @Pointcut("@annotation(com.ecommerce.annotation.OperationLog)")
    public void logPointCut() {
    }

    @Around("logPointCut()")
    public Object around(ProceedingJoinPoint point) throws Throwable {
        long beginTime = System.currentTimeMillis();
        Object result = point.proceed();
        long costTime = System.currentTimeMillis() - beginTime;

        saveLog(point, result, costTime);

        return result;
    }

    @Async
    public void saveLog(ProceedingJoinPoint point, Object result, long costTime) {
        MethodSignature signature = (MethodSignature) point.getSignature();
        Method method = signature.getMethod();

        OperationLog operationLog = method.getAnnotation(OperationLog.class);

        String className = point.getTarget().getClass().getName();
        String methodName = method.getName();
        Object[] args = point.getArgs();

        String params = null;
        try {
            params = JSON.toJSONString(args);
        } catch (Exception e) {
            params = "参数序列化失败";
        }

        String resultJson = null;
        try {
            resultJson = JSON.toJSONString(result);
        } catch (Exception e) {
            resultJson = "返回值序列化失败";
        }

        log.info("操作日志 - 标题: {}, 业务类型: {}, 操作人: {}, 操作时间: {}, 方法: {}, 参数: {}, 返回结果: {}, 耗时: {}ms",
                operationLog.title(),
                operationLog.businessType(),
                getCurrentOperator(),
                LocalDateTime.now(),
                className + "." + methodName,
                params,
                resultJson,
                costTime);
    }

    private String getCurrentOperator() {
        Long adminId = UserContext.getAdminId();
        if (adminId != null) {
            return "admin:" + adminId;
        }
        Long userId = UserContext.getUserId();
        if (userId != null) {
            return "user:" + userId;
        }
        return "system";
    }
}
