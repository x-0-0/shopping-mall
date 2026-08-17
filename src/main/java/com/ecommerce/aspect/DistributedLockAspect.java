package com.ecommerce.aspect;

import com.ecommerce.annotation.DistributedLock;
import com.ecommerce.exception.BusinessException;
import com.ecommerce.lock.RedissonDistributedLock;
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
public class DistributedLockAspect {

    @Resource
    private RedissonDistributedLock distributedLock;

    private final SpelExpressionParser parser = new SpelExpressionParser();
    private final DefaultParameterNameDiscoverer discoverer = new DefaultParameterNameDiscoverer();

    @Pointcut("@annotation(com.ecommerce.annotation.DistributedLock)")
    public void lockPointCut() {
    }

    @Around("lockPointCut()")
    public Object around(ProceedingJoinPoint point) throws Throwable {
        MethodSignature signature = (MethodSignature) point.getSignature();
        Method method = signature.getMethod();
        DistributedLock annotation = method.getAnnotation(DistributedLock.class);

        String key = parseKey(annotation.key(), method, point.getArgs());

        boolean locked = distributedLock.tryLock(key, annotation.waitTime(), annotation.leaseTime(), annotation.timeUnit());
        if (!locked) {
            throw new BusinessException(annotation.errorMsg());
        }

        try {
            return point.proceed();
        } finally {
            distributedLock.unlock(key);
        }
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
