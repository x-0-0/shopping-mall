package com.ecommerce.aspect;

import com.alibaba.fastjson2.JSON;
import com.ecommerce.dto.AdminLoginDTO;
import com.ecommerce.dto.UserLoginDTO;
import com.ecommerce.dto.UserRegisterDTO;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

@Aspect
@Slf4j
@Component
public class LogSensitiveDataAspect {

    @Around("execution(* com.ecommerce.controller..*(..))")
    public Object logSensitiveData(ProceedingJoinPoint joinPoint) throws Throwable {
        Object[] args = joinPoint.getArgs();
        Object[] maskedArgs = new Object[args.length];

        for (int i = 0; i < args.length; i++) {
            maskedArgs[i] = maskObject(args[i]);
        }

        log.info("请求: {} - 参数: {}",
                joinPoint.getSignature().getName(),
                JSON.toJSONString(maskedArgs));

        Object result = joinPoint.proceed();

        if (result != null) {
            log.info("响应: {} - 数据类型: {}",
                    joinPoint.getSignature().getName(),
                    result.getClass().getSimpleName());
        }

        return result;
    }

    private Object maskObject(Object obj) {
        if (obj == null) {
            return null;
        }
        if (obj instanceof String) {
            String str = (String) obj;
            if (str.matches("^1[3-9]\\d{9}$")) {
                return str.replaceAll("(\\d{3})\\d{4}(\\d{4})", "$1****$2");
            }
            if (str.matches("^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$")) {
                return str.replaceAll("(^[a-zA-Z0-9])[a-zA-Z0-9._%+-]*(@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$)", "$1***$2");
            }
            return str;
        }
        if (obj instanceof UserLoginDTO) {
            UserLoginDTO dto = new UserLoginDTO();
            dto.setAccount(((UserLoginDTO) obj).getAccount());
            dto.setPassword("******");
            dto.setCaptcha("******");
            dto.setCaptchaId(((UserLoginDTO) obj).getCaptchaId());
            return dto;
        }
        if (obj instanceof AdminLoginDTO) {
            AdminLoginDTO dto = new AdminLoginDTO();
            dto.setUsername(((AdminLoginDTO) obj).getUsername());
            dto.setPassword("******");
            dto.setCaptchaKey(((AdminLoginDTO) obj).getCaptchaKey());
            dto.setCaptchaCode("******");
            return dto;
        }
        if (obj instanceof UserRegisterDTO) {
            UserRegisterDTO dto = new UserRegisterDTO();
            dto.setPhone(maskPhone(((UserRegisterDTO) obj).getPhone()));
            dto.setPassword("******");
            dto.setUsername(((UserRegisterDTO) obj).getUsername());
            return dto;
        }
        return obj;
    }

    private String maskPhone(String phone) {
        if (phone == null || phone.length() < 11) {
            return phone;
        }
        return phone.replaceAll("(\\d{3})\\d{4}(\\d{4})", "$1****$2");
    }
}