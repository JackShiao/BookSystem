package com.jackshiao.booksystem.service.impl;

import java.util.Map;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.jackshiao.booksystem.common.BusinessException;
import com.jackshiao.booksystem.common.JwtUtil;
import com.jackshiao.booksystem.dao.UserDao;
import com.jackshiao.booksystem.dto.LoginRequest;
import com.jackshiao.booksystem.dto.LoginResponse;
import com.jackshiao.booksystem.dto.RegisterRequest;
import com.jackshiao.booksystem.service.UserService;

@Service
public class UserServiceImpl implements UserService {

    private final UserDao userDao;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public UserServiceImpl(UserDao userDao, PasswordEncoder passwordEncoder, JwtUtil jwtUtil) {
        this.userDao = userDao;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    @Override
    public LoginResponse login(LoginRequest request) {
        Map<String, Object> user = userDao.getUserByPhone(request.getPhoneNumber());
        if (user == null) {
            throw new BusinessException("手機號碼或密碼錯誤");
        }
        String storedPassword = (String) user.get("password");
        if (!passwordEncoder.matches(request.getPassword(), storedPassword)) {
            throw new BusinessException("手機號碼或密碼錯誤");
        }
        Long userId = ((Number) user.get("user_id")).longValue();
        String userName = (String) user.get("user_name");
        userDao.updateLastLogin(userId);
        String token = jwtUtil.generateToken(userId, userName);
        return new LoginResponse(token, userId, userName);
    }

    @Override
    public void register(RegisterRequest request) {
        String hashedPassword = passwordEncoder.encode(request.getPassword());
        int result = userDao.registerUser(
                request.getPhoneNumber(),
                hashedPassword,
                request.getUserName());
        if (result == 0) {
            throw new BusinessException("此手機號碼已被註冊");
        }
        if (result != 1) {
            throw new BusinessException("註冊失敗，請稍後再試");

        }
    }

}
