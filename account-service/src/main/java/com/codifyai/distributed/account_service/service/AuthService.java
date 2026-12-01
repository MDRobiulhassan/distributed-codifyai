package com.codifyai.distributed.account_service.service;

import com.codifyai.distributed.account_service.dto.request.auth.LoginRequest;
import com.codifyai.distributed.account_service.dto.request.auth.SignupRequest;
import com.codifyai.distributed.account_service.dto.response.auth.AuthResponse;

public interface AuthService {

    AuthResponse signup(SignupRequest request);

    AuthResponse login(LoginRequest request);
}
