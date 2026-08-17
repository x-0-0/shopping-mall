package com.ecommerce.exception;

import com.alibaba.fastjson2.JSON;
import com.ecommerce.common.Result;
import com.ecommerce.common.ResultCode;
import com.ecommerce.enums.BusinessErrorCode;
import com.ecommerce.utils.RedisUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @Resource
    private RedisUtil redisUtil;

    @ExceptionHandler(BusinessException.class)
    public Result<Void> handleBusinessException(BusinessException e, HttpServletRequest request) {
        log.warn("业务异常[{}]: {} - {}", e.getCode(), request.getRequestURI(), e.getMessage());

        recordErrorCount(e.getCode());

        return Result.error(e.getCode(), e.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Result<Void> handleMethodArgumentNotValidException(MethodArgumentNotValidException e, HttpServletRequest request) {
        log.warn("参数校验异常: {} - {}", request.getRequestURI(), e.getMessage());

        List<FieldError> fieldErrors = e.getBindingResult().getFieldErrors();
        Map<String, String> errorMap = fieldErrors.stream()
                .collect(Collectors.toMap(
                        FieldError::getField,
                        FieldError::getDefaultMessage,
                        (existing, replacement) -> existing
                ));

        recordErrorCount(ResultCode.PARAM_ERROR.getCode());

        return Result.error(ResultCode.PARAM_ERROR, JSON.toJSONString(errorMap));
    }

    @ExceptionHandler(BindException.class)
    public Result<Void> handleBindException(BindException e, HttpServletRequest request) {
        log.warn("参数绑定异常: {} - {}", request.getRequestURI(), e.getMessage());

        List<FieldError> fieldErrors = e.getBindingResult().getFieldErrors();
        String message = fieldErrors.stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.joining(", "));

        recordErrorCount(ResultCode.PARAM_ERROR.getCode());

        return Result.error(ResultCode.PARAM_ERROR, message);
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public Result<Void> handleMissingServletRequestParameterException(MissingServletRequestParameterException e, HttpServletRequest request) {
        log.warn("缺少请求参数: {} - {}", request.getRequestURI(), e.getMessage());
        String message = "缺少必要参数: " + e.getParameterName();

        recordErrorCount(ResultCode.PARAM_ERROR.getCode());

        return Result.error(ResultCode.PARAM_ERROR, message);
    }

    @ExceptionHandler(RateLimitException.class)
    public Result<Void> handleRateLimitException(RateLimitException e, HttpServletRequest request) {
        log.warn("限流异常: {} - {}", request.getRequestURI(), e.getMessage());

        recordErrorCount(BusinessErrorCode.RATE_LIMIT_EXCEEDED.getCode());

        return Result.error(BusinessErrorCode.RATE_LIMIT_EXCEEDED.getCode(), e.getMessage());
    }

    @ExceptionHandler(TokenExpiredException.class)
    public Result<Void> handleTokenExpiredException(TokenExpiredException e, HttpServletRequest request) {
        log.warn("Token过期: {}", request.getRequestURI());

        recordErrorCount(BusinessErrorCode.USER_NOT_LOGIN.getCode());

        return Result.error(BusinessErrorCode.USER_NOT_LOGIN.getCode(), "登录已过期，请重新登录");
    }

    @ExceptionHandler(Exception.class)
    public Result<Void> handleException(Exception e, HttpServletRequest request) {
        log.error("系统异常: {} - {}", request.getRequestURI(), e.getMessage(), e);

        recordErrorCount(BusinessErrorCode.SERVER_ERROR.getCode());

        if (isProduction()) {
            return Result.error(BusinessErrorCode.SERVER_ERROR.getCode(), "服务器内部错误");
        }
        return Result.error(BusinessErrorCode.SERVER_ERROR.getCode(), e.getMessage());
    }

    private void recordErrorCount(Integer code) {
        if (redisUtil == null) {
            return;
        }
        try {
            String errorKey = "mall:error:count:" + code + ":" + LocalDate.now();
            redisUtil.incr(errorKey, 1);
            redisUtil.expire(errorKey, 24, TimeUnit.HOURS);
        } catch (Exception e) {
            log.debug("记录错误计数失败", e);
        }
    }

    private boolean isProduction() {
        String profile = System.getProperty("spring.profiles.active", "dev");
        return "prod".equals(profile);
    }
}