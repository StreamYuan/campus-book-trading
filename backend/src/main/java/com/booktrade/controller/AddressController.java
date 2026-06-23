package com.booktrade.controller;

import com.booktrade.entity.Address;
import com.booktrade.service.AddressService;
import com.booktrade.util.JwtUtil;
import com.booktrade.vo.ResultVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/**
 * 地址控制器
 */
@RestController
@RequestMapping("/api/address")
@RequiredArgsConstructor
public class AddressController {

    private final AddressService addressService;
    private final JwtUtil jwtUtil;

    /**
     * 获取地址列表
     */
    @GetMapping("/list")
    public ResultVO<List<Address>> getAddressList(@RequestHeader("Authorization") String authHeader) {
        var token = authHeader.replace("Bearer ", "");
        var userId = jwtUtil.getUserIdFromToken(token);
        var list = addressService.listByUser(userId);
        return ResultVO.success(list);
    }

    /**
     * 添加地址
     */
    @PostMapping("/add")
    public ResultVO<Void> addAddress(@RequestHeader("Authorization") String authHeader,
                                     @RequestBody Address address) {
        var token = authHeader.replace("Bearer ", "");
        var userId = jwtUtil.getUserIdFromToken(token);
        addressService.add(userId, address);
        return ResultVO.success("添加成功", null);
    }

    /**
     * 修改地址
     */
    @PutMapping("/{id}")
    public ResultVO<Void> updateAddress(@RequestHeader("Authorization") String authHeader,
                                        @PathVariable Long id,
                                        @RequestBody Address address) {
        var token = authHeader.replace("Bearer ", "");
        var userId = jwtUtil.getUserIdFromToken(token);
        address.setId(id);
        addressService.update(userId, address);
        return ResultVO.success("修改成功", null);
    }

    /**
     * 删除地址
     */
    @DeleteMapping("/{id}")
    public ResultVO<Void> deleteAddress(@RequestHeader("Authorization") String authHeader,
                                        @PathVariable Long id) {
        var token = authHeader.replace("Bearer ", "");
        var userId = jwtUtil.getUserIdFromToken(token);
        addressService.delete(userId, id);
        return ResultVO.success("删除成功", null);
    }

    /**
     * 设为默认地址
     */
    @PutMapping("/{id}/default")
    public ResultVO<Void> setDefaultAddress(@RequestHeader("Authorization") String authHeader,
                                            @PathVariable Long id) {
        var token = authHeader.replace("Bearer ", "");
        var userId = jwtUtil.getUserIdFromToken(token);
        var address = new Address();
        address.setId(id);
        address.setIsDefault(1);
        addressService.update(userId, address);
        return ResultVO.success("设置成功", null);
    }
}
