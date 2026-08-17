package com.ecommerce.controller;

import com.ecommerce.common.Result;
import com.ecommerce.dto.AddressAddDTO;
import com.ecommerce.dto.AddressUpdateDTO;
import com.ecommerce.service.UmsUserAddressService;
import com.ecommerce.vo.AddressVO;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/address")
public class UserAddressController {

    @Resource
    private UmsUserAddressService addressService;

    @GetMapping("/list")
    public Result<List<AddressVO>> list() {
        List<AddressVO> list = addressService.listAddress();
        return Result.ok(list);
    }

    @GetMapping("/{id}")
    public Result<AddressVO> getById(@PathVariable Long id) {
        AddressVO vo = addressService.getDetailById(id);
        return Result.ok(vo);
    }

    @PostMapping
    public Result<Void> add(@Valid @RequestBody AddressAddDTO dto) {
        addressService.add(dto);
        return Result.ok();
    }

    @PutMapping
    public Result<Void> update(@Valid @RequestBody AddressUpdateDTO dto) {
        addressService.update(dto);
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        addressService.delete(id);
        return Result.ok();
    }

    @PutMapping("/{id}/default")
    public Result<Void> setDefault(@PathVariable Long id) {
        addressService.setDefault(id);
        return Result.ok();
    }
}
