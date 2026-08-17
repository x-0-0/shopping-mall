package com.ecommerce.controller.admin;

import com.ecommerce.common.PageResult;
import com.ecommerce.common.Result;
import com.ecommerce.dto.UserQueryDTO;
import com.ecommerce.dto.UserUpdateDTO;
import com.ecommerce.service.UmsUserService;
import com.ecommerce.vo.UserDetailVO;
import com.ecommerce.vo.UserListVO;
import com.ecommerce.vo.UserStatsVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Api(tags = "管理端-用户管理")
@RestController
@RequestMapping("/admin/user")
public class AdminUserController {

    @Autowired
    private UmsUserService userService;

    @ApiOperation("分页查询用户列表")
    @GetMapping("/page")
    public Result<PageResult<UserListVO>> page(UserQueryDTO dto,
                                                @RequestParam(defaultValue = "1") Integer pageNum,
                                                @RequestParam(defaultValue = "10") Integer pageSize) {
        return Result.ok(userService.listUserPage(dto, pageNum, pageSize));
    }

    @ApiOperation("获取用户详情")
    @GetMapping("/{id}")
    public Result<UserDetailVO> getDetail(@PathVariable Long id) {
        return Result.ok(userService.getUserDetail(id));
    }

    @ApiOperation("更新用户信息")
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody UserUpdateDTO dto) {
        userService.updateUserByAdmin(id, dto);
        return Result.ok();
    }

    @ApiOperation("启用用户")
    @PutMapping("/enable/{id}")
    public Result<Void> enable(@PathVariable Long id) {
        userService.enableUser(id);
        return Result.ok();
    }

    @ApiOperation("禁用用户")
    @PutMapping("/disable/{id}")
    public Result<Void> disable(@PathVariable Long id) {
        userService.disableUser(id);
        return Result.ok();
    }

    @ApiOperation("批量启用")
    @PutMapping("/batchEnable")
    public Result<Void> batchEnable(@RequestBody List<Long> ids) {
        userService.batchEnableUsers(ids);
        return Result.ok();
    }

    @ApiOperation("批量禁用")
    @PutMapping("/batchDisable")
    public Result<Void> batchDisable(@RequestBody List<Long> ids) {
        userService.batchDisableUsers(ids);
        return Result.ok();
    }

    @ApiOperation("获取用户统计")
    @GetMapping("/stats")
    public Result<UserStatsVO> getStats() {
        return Result.ok(userService.getUserStats());
    }

    @ApiOperation("调整用户积分")
    @PutMapping("/points/{id}")
    public Result<Void> adjustPoints(@PathVariable Long id, @RequestParam Integer points) {
        userService.adjustUserPoints(id, points);
        return Result.ok();
    }

    @ApiOperation("调整用户成长值")
    @PutMapping("/growth/{id}")
    public Result<Void> adjustGrowth(@PathVariable Long id, @RequestParam Integer growth) {
        userService.adjustUserGrowth(id, growth);
        return Result.ok();
    }

    @ApiOperation("导出用户列表")
    @GetMapping("/export")
    public ResponseEntity<byte[]> export(UserQueryDTO dto) {
        byte[] data = userService.exportUsers(dto);

        String filename = "users_" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")) + ".xlsx";
        String encodedFilename = URLEncoder.encode(filename, StandardCharsets.UTF_8).replace("+", "%20");

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
        headers.setContentDispositionFormData("attachment", encodedFilename);
        headers.set(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + encodedFilename + "\"; filename*=UTF-8''" + encodedFilename);

        return ResponseEntity.ok().headers(headers).body(data);
    }
}