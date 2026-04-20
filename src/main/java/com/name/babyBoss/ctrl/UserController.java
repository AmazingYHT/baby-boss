package com.name.babyBoss.ctrl;

import com.name.babyBoss.common.TokenUtil;
import com.name.babyBoss.model.dto.LoginRequest;
import com.name.babyBoss.model.entity.User;
import com.name.babyBoss.model.vo.LoginResponse;
import com.name.babyBoss.model.vo.basic.MyResponse;
import com.name.babyBoss.model.vo.UserVO;
import com.name.babyBoss.service.UserService;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

/**
 * 用户控制器
 * 处理用户登录、注册、登出、信息查询等请求
 */
@RestController
@RequestMapping("/api/user")
public class UserController {

    @Resource
    private UserService userService;

    /**
     * 用户登录
     * 如果用户不存在则自动注册
     */
    @PostMapping("/login")
    public MyResponse<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        String usernameOrPhone = request.getUsername() != null ? request.getUsername() : request.getPhone();
        User user = userService.loginOrRegister(usernameOrPhone);
        UserVO userVO = userService.convertToVO(user);

        // 生成简单 token（实际项目应使用 JWT）
        String token = UUID.randomUUID().toString().replace("-", "");

        // 缓存 token 与 userId 的映射
        TokenUtil.put(token, user.getId());

        LoginResponse response = new LoginResponse(token, userVO);
        return MyResponse.newInstance(response);
    }

    /**
     * 用户登出
     * 清除用户会话/Token
     */
    @PostMapping("/logout")
    public MyResponse<Void> logout(@RequestHeader(value = "Authorization", required = false) String token) {
        // 清除用户会话/Token
        if (token != null && !token.isEmpty()) {
            TokenUtil.remove(token);
        }
        return MyResponse.newInstance();
    }

    /**
     * 用户注册
     * 新用户注册，如果用户已存在则提示错误
     */
    @PostMapping("/register")
    public MyResponse<LoginResponse> register(@Valid @RequestBody LoginRequest request) {
        String usernameOrPhone = request.getUsername() != null ? request.getUsername() : request.getPhone();
        if (usernameOrPhone == null || usernameOrPhone.trim().isEmpty()) {
            throw new IllegalArgumentException("用户名或手机号不能为空");
        }
        User user = userService.loginOrRegister(usernameOrPhone);
        UserVO userVO = userService.convertToVO(user);

        String token = UUID.randomUUID().toString().replace("-", "");
        LoginResponse response = new LoginResponse(token, userVO);
        return MyResponse.newInstance(response);
    }

    /**
     * 获取用户信息
     */
    @GetMapping("/info")
    public MyResponse<UserVO> getUserInfo(@RequestParam String userId) {
        User user = userService.getUserById(userId);
        UserVO userVO = userService.convertToVO(user);
        return MyResponse.newInstance(userVO);
    }
}
