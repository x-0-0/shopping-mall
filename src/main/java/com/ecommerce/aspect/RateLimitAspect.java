package com.ecommerce.aspect;

import com.ecommerce.annotation.RateLimit;
import com.ecommerce.context.UserContext;
import com.ecommerce.exception.BusinessException;
import com.ecommerce.limit.SlidingWindowRateLimiter;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.lang.reflect.Method;

@Slf4j
@Aspect
@Component
public class RateLimitAspect {

    @Resource
    private SlidingWindowRateLimiter rateLimiter;

    @Pointcut("@annotation(com.ecommerce.annotation.RateLimit)")
    public void rateLimitPointCut() {
    }

    @Around("rateLimitPointCut()")
    public Object around(ProceedingJoinPoint point) throws Throwable {
        MethodSignature signature = (MethodSignature) point.getSignature();
        Method method = signature.getMethod();
        RateLimit annotation = method.getAnnotation(RateLimit.class);

        String key = buildKey(annotation, method);

        boolean allowed = rateLimiter.tryAcquire(key, annotation.limit(), annotation.windowSeconds());
        if (!allowed) {
            throw new BusinessException(annotation.message());
        }

        return point.proceed();
    }

    private String buildKey(RateLimit annotation, Method method) {
        String baseKey = annotation.key();
        if (baseKey.isEmpty()) {
            baseKey = method.getDeclaringClass().getSimpleName() + ":" + method.getName();
        }

        switch (annotation.rateType()) {
            case IP:
                String ip = getClientIp();
                return baseKey + ":ip:" + ip;
            case USER:
                Long userId = UserContext.getUserId();
                if (userId != null) {
                    return baseKey + ":user:" + userId;
                }
                Long adminId = UserContext.getAdminId();
                if (adminId != null) {
                    return baseKey + ":admin:" + adminId;
                }
                return baseKey + ":ip:" + getClientIp();
            default:
                return baseKey;
        }
    }

    private String getClientIp() {
        try {
            ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attributes == null) {
                return "unknown";
            }
            HttpServletRequest request = attributes.getRequest();
            String ip = request.getHeader("X-Forwarded-For");
            if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
                ip = request.getHeader("X-Real-IP");
            }
            if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
                ip = request.getHeader("Proxy-Client-IP");
            }
            if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
                ip = request.getHeader("WL-Proxy-Client-IP");
            }
            if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
                ip = request.getRemoteAddr();
            }
            if (ip != null && ip.contains(",")) {
                ip = ip.split(",")[0].trim();
            }
            return ip != null ? ip : "unknown";
        } catch (Exception e) {
            log.warn("RateLimitAspect getClientIp error", e);
            return "unknown";
        }
    }
}
