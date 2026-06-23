package com.booktrade.controller;

import com.booktrade.dto.LoginDTO;
import com.booktrade.dto.PasswordUpdateDTO;
import com.booktrade.dto.RegisterDTO;
import com.booktrade.service.FileService;
import com.booktrade.service.UserService;
import com.booktrade.util.JwtUtil;
import com.booktrade.vo.ResultVO;
import com.booktrade.vo.UserVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

/**
 * 用户控制器
 */
@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final JwtUtil jwtUtil;
    private final FileService fileService;

    /**
     * 用户注册
     */
    @PostMapping("/register")
    public ResultVO<Void> register(@Valid @RequestBody RegisterDTO dto) {
        userService.register(dto);
        return ResultVO.success("注册成功", null);
    }

    /**
     * 用户登录
     */
    @PostMapping("/login")
    public ResultVO<UserVO> login(@Valid @RequestBody LoginDTO dto) {
        var userVO = userService.login(dto);
        return ResultVO.success("登录成功", userVO);
    }

    /**
     * 获取当前用户信息
     */
    @GetMapping("/info")
    public ResultVO<UserVO> getUserInfo(@RequestHeader("Authorization") String authHeader) {
        var token = authHeader.replace("Bearer ", "");
        var userId = jwtUtil.getUserIdFromToken(token);
        var userVO = userService.getUserInfo(userId);
        return ResultVO.success(userVO);
    }

    /**
     * 修改用户信息
     */
    @PutMapping("/info")
    public ResultVO<Void> updateUserInfo(@RequestHeader("Authorization") String authHeader,
                                         @RequestBody UserVO userVO) {
        var token = authHeader.replace("Bearer ", "");
        var userId = jwtUtil.getUserIdFromToken(token);
        userService.updateUserInfo(userId, userVO);
        return ResultVO.success("修改成功", null);
    }

    /**
     * 修改密码
     */
    @PutMapping("/password")
    public ResultVO<Void> updatePassword(@RequestHeader("Authorization") String authHeader,
                                         @Valid @RequestBody PasswordUpdateDTO dto) {
        var token = authHeader.replace("Bearer ", "");
        var userId = jwtUtil.getUserIdFromToken(token);
        userService.updatePassword(userId, dto);
        return ResultVO.success("密码修改成功", null);
    }

    /**
     * 上传头像
     */
    @PostMapping("/avatar")
    public ResultVO<String> uploadAvatar(@RequestHeader("Authorization") String authHeader,
                                         @RequestParam("file") MultipartFile file) {
        var token = authHeader.replace("Bearer ", "");
        var userId = jwtUtil.getUserIdFromToken(token);
        var url = fileService.uploadFile(file, "avatar");
        userService.updateAvatar(userId, url);
        return ResultVO.success("头像上传成功", url);
    }

    /**
     * 获取信用分
     */
    @GetMapping("/credit")
    public ResultVO<Integer> getCreditScore(@RequestHeader("Authorization") String authHeader) {
        var token = authHeader.replace("Bearer ", "");
        var userId = jwtUtil.getUserIdFromToken(token);
        var userVO = userService.getUserInfo(userId);
        return ResultVO.success(userVO.getCreditScore());
    }
}