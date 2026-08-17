package com.ecommerce.controller;

import com.ecommerce.annotation.RateLimit;
import com.ecommerce.annotation.RateLimit.RateType;
import com.ecommerce.common.Result;
import com.ecommerce.dto.UserLoginBySmsDTO;
import com.ecommerce.dto.UserLoginDTO;
import com.ecommerce.dto.UserRegisterDTO;
import com.ecommerce.dto.UserUpdateDTO;
import com.ecommerce.service.UmsUserService;
import com.ecommerce.vo.UserInfoVO;
import com.ecommerce.vo.UserLoginVO;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.math.BigDecimal;

@RestController
@RequestMapping("/user")
public class UserController {

    @Resource
    private UmsUserService userService;

    @RateLimit(key = "user:register", limit = 5, windowSeconds = 3600, rateType = RateType.IP, message = "注册过于频繁，请稍后再试")
    @PostMapping("/register")
    public Result<Void> register(@Valid @RequestBody UserRegisterDTO dto) {
        userService.register(dto);
        return Result.ok();
    }

    @RateLimit(key = "user:login", limit = 10, windowSeconds = 60, rateType = RateType.IP, message = "登录过于频繁，请稍后再试")
    @PostMapping("/login/password")
    public Result<UserLoginVO> loginByPassword(@Valid @RequestBody UserLoginDTO dto) {
        UserLoginVO vo = userService.loginByPassword(dto);
        return Result.ok(vo);
    }

    @RateLimit(key = "user:login:sms", limit = 5, windowSeconds = 60, rateType = RateType.IP, message = "验证码登录过于频繁，请稍后再试")
    @PostMapping("/login/sms")
    public Result<UserLoginVO> loginBySms(@Valid @RequestBody UserLoginBySmsDTO dto) {
        UserLoginVO vo = userService.loginBySms(dto);
        return Result.ok(vo);
    }

    @PostMapping("/logout")
    public Result<Void> logout() {
        userService.logout();
        return Result.ok();
    }

    @GetMapping("/info")
    public Result<UserInfoVO> getUserInfo() {
        UserInfoVO vo = userService.getUserInfo();
        return Result.ok(vo);
    }

    @PutMapping("/info")
    public Result<Void> updateUserInfo(@RequestBody UserUpdateDTO dto) {
        userService.updateUserInfo(dto);
        return Result.ok();
    }

    @GetMapping("/points")
    public Result<Integer> getUserPoints() {
        Integer points = userService.getUserPoints();
        return Result.ok(points);
    }

    @RateLimit(key = "user:sms", limit = 1, windowSeconds = 60, rateType = RateType.IP, message = "验证码发送过于频繁，请1分钟后再试")
    @PostMapping("/sms-code")
    public Result<Void> sendSmsCode(@RequestParam String phone) {
        userService.sendSmsCode(phone);
        return Result.ok();
    }
}
