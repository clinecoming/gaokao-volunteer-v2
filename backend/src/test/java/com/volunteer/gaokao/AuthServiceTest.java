package com.volunteer.gaokao;

import com.volunteer.gaokao.common.ApiException;
import com.volunteer.gaokao.common.JwtUtil;
import com.volunteer.gaokao.dto.LoginRequest;
import com.volunteer.gaokao.dto.RegisterRequest;
import com.volunteer.gaokao.entity.User;
import com.volunteer.gaokao.mapper.UserMapper;
import com.volunteer.gaokao.service.impl.AuthServiceImpl;
import com.volunteer.gaokao.vo.LoginResponse;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class AuthServiceTest {

    private AuthServiceImpl buildService(UserMapper mapper) {
        JwtUtil jwt = new JwtUtil("test-secret-key-0123456789-0123456789-0123456789", 24);
        return new AuthServiceImpl(mapper, jwt);
    }

    @Test
    void 登录成功返回token() {
        UserMapper mapper = mock(UserMapper.class);
        User user = new User();
        user.setId(1L);
        user.setUsername("test");
        user.setPassword(new BCryptPasswordEncoder().encode("pass123"));
        user.setRole("USER");
        user.setNickname("测试");
        when(mapper.selectOne(any())).thenReturn(user);

        AuthServiceImpl svc = buildService(mapper);
        LoginRequest req = new LoginRequest();
        req.setUsername("test");
        req.setPassword("pass123");

        LoginResponse resp = svc.login(req);
        assertNotNull(resp.getToken());
        assertEquals("test", resp.getUsername());
        assertEquals("USER", resp.getRole());
    }

    @Test
    void 密码错误抛异常() {
        UserMapper mapper = mock(UserMapper.class);
        User user = new User();
        user.setId(1L);
        user.setUsername("test");
        user.setPassword(new BCryptPasswordEncoder().encode("pass123"));
        when(mapper.selectOne(any())).thenReturn(user);

        AuthServiceImpl svc = buildService(mapper);
        LoginRequest req = new LoginRequest();
        req.setUsername("test");
        req.setPassword("wrong");

        assertThrows(ApiException.class, () -> svc.login(req));
    }

    @Test
    void 用户名不存在抛异常() {
        UserMapper mapper = mock(UserMapper.class);
        when(mapper.selectOne(any())).thenReturn(null);

        AuthServiceImpl svc = buildService(mapper);
        LoginRequest req = new LoginRequest();
        req.setUsername("nobody");
        req.setPassword("pass123");

        assertThrows(ApiException.class, () -> svc.login(req));
    }

    @Test
    void 注册成功返回token() {
        UserMapper mapper = mock(UserMapper.class);
        when(mapper.selectCount(any())).thenReturn(0L);

        AuthServiceImpl svc = buildService(mapper);
        RegisterRequest req = new RegisterRequest();
        req.setUsername("newuser");
        req.setPassword("newpass123");

        LoginResponse resp = svc.register(req);
        assertNotNull(resp.getToken());
        assertEquals("USER", resp.getRole());
    }

    @Test
    void 用户名重复抛异常() {
        UserMapper mapper = mock(UserMapper.class);
        when(mapper.selectCount(any())).thenReturn(1L);

        AuthServiceImpl svc = buildService(mapper);
        RegisterRequest req = new RegisterRequest();
        req.setUsername("dup");
        req.setPassword("pass123");

        assertThrows(ApiException.class, () -> svc.register(req));
    }
}
