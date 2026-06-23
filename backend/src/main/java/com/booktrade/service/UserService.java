package com.booktrade.service;

import com.booktrade.dto.LoginDTO;
import com.booktrade.dto.PasswordUpdateDTO;
import com.booktrade.dto.RegisterDTO;
import com.booktrade.vo.UserVO;

/**
 * 用户服务接口
 */
public interface UserService {

    /**
     * 用户注册
     */
    void register(RegisterDTO dto);

    /**
     * 用户登录，返回JWT token
     */
    UserVO login(LoginDTO dto);

    /**
     * 获取当前用户信息
     */
    UserVO getUserInfo(Long userId);

    /**
     * 修改用户信息
     */
    void updateUserInfo(Long userId, UserVO userVO);

    /**
     * 修改密码
     */
    void updatePassword(Long userId, PasswordUpdateDTO dto);

    /**
     * 更新头像
     */
    void updateAvatar(Long userId, String avatarUrl);

    /**
     * 调整信用分（正数加分，负数扣分）
     */
    void updateCreditScore(Long userId, int delta);
}