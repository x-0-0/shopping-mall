package com.ecommerce.aspect;

import com.alibaba.fastjson2.JSON;
import com.ecommerce.annotation.CacheResult;
import com.ecommerce.cache.CacheService;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.core.DefaultParameterNameDiscoverer;
import org.springframework.expression.EvaluationContext;
import org.springframework.expression.Expression;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.expression.spel.support.StandardEvaluationContext;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.lang.reflect.Method;

@Slf4j
@Aspect
@Component
public class CacheAspect {

    @Resource
    private CacheService cacheService;

    private final SpelExpressionParser parser = new SpelExpressionParser();
    private final DefaultParameterNameDiscoverer discoverer = new DefaultParameterNameDiscoverer();

    private static final String NULL_CACHE_VALUE = "NULL_CACHE_VALUE";

    @Pointcut("@annotation(com.ecommerce.annotation.CacheResult)")
    public void cachePointCut() {
    }

    @Around("cachePointCut()")
    public Object around(ProceedingJoinPoint point) throws Throwable {
        MethodSignature signature = (MethodSignature) point.getSignature();
        Method method = signature.getMethod();
        CacheResult annotation = method.getAnnotation(CacheResult.class);

        String key = parseKey(annotation.key(), method, point.getArgs());

        try {
            Object cacheValue = cacheService.get(key);
            if (cacheValue != null) {
                if (NULL_CACHE_VALUE.equals(cacheValue)) {
                    return null;
                }
                return cacheValue;
            }
        } catch (Exception e) {
            log.warn("CacheAspect get cache error, key: {}", key, e);
        }

        Object result = point.proceed();

        try {
            if (result == null) {
                if (annotation.cacheNull()) {
                    cacheService.set(key, NULL_CACHE_VALUE, annotation.expire(), annotation.timeUnit());
                }
            } else {
                if (annotation.randomExpire()) {
                    cacheService.setWithRandomExpire(key, result, annotation.expire(), annotation.maxRandom(), annotation.timeUnit());
                } else {
                    cacheService.set(key, result, annotation.expire(), annotation.timeUnit());
                }
            }
        } catch (Exception e) {
            log.warn("CacheAspect set cache error, key: {}", key, e);
        }

        return result;
    }

    private String parseKey(String key, Method method, Object[] args) {
        if (!key.contains("#")) {
            return key;
        }

        EvaluationContext context = new StandardEvaluationContext();
        String[] paramNames = discoverer.getParameterNames(method);
        if (paramNames != null) {
            for (int i = 0; i < paramNames.length; i++) {
                context.setVariable(paramNames[i], args[i]);
            }
        }

        Expression expression = parser.parseExpression(key);
        Object value = expression.getValue(context);
        return value != null ? value.toString() : key;
    }
}
