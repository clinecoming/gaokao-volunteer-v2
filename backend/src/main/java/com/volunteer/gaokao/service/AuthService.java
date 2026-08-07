package com.volunteer.gaokao.service;

import com.volunteer.gaokao.dto.LoginRequest;
import com.volunteer.gaokao.dto.RegisterRequest;
import com.volunteer.gaokao.vo.LoginResponse;

public interface AuthService {
    LoginResponse login(LoginRequest request);
    LoginResponse register(RegisterRequest request);
}
