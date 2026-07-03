package com.jackshiao.booksystem.service;

import com.jackshiao.booksystem.dto.LoginRequest;
import com.jackshiao.booksystem.dto.LoginResponse;
import com.jackshiao.booksystem.dto.RegisterRequest;

public interface UserService {
    void register(RegisterRequest request);

    LoginResponse login(LoginRequest request);
}
