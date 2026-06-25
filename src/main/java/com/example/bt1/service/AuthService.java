package com.example.bt1.service;

import java.util.List;

import lombok.RequiredArgsConstructor;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.example.bt1.dto.AuthResponse;
import com.example.bt1.dto.LoginRequest;
import com.example.bt1.dto.MessageResponse;
import com.example.bt1.dto.RefreshTokenRequest;
import com.example.bt1.entity.Employee;
import com.example.bt1.entity.Token;
import com.example.bt1.entity.TokenType;
import com.example.bt1.repository.EmployeeRepository;
import com.example.bt1.repository.TokenRepository;
import com.example.bt1.security.JwtService;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final AuthenticationManager authenticationManager;
    private final EmployeeRepository employeeRepository;
    private final TokenRepository tokenRepository;
    private final JwtService jwtService;

    public AuthResponse login(LoginRequest request) {
        try {
            authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(request.username(), request.password()));
        } catch (BadCredentialsException ex) {
            throw new IllegalArgumentException("Sai tên đăng nhập hoặc mật khẩu");
        }
        Employee employee = employeeRepository.findByUsername(request.username()).orElseThrow();
        revokeAllActiveTokens(employee);
        String accessToken = jwtService.generateAccessToken(employee);
        String refreshToken = jwtService.generateRefreshToken(employee);
        tokenRepository.save(Token.builder().tokenValue(accessToken).tokenType(TokenType.ACCESS).revoked(false).expired(false).employee(employee).build());
        tokenRepository.save(Token.builder().tokenValue(refreshToken).tokenType(TokenType.REFRESH).revoked(false).expired(false).employee(employee).build());
        return new AuthResponse(accessToken, refreshToken, "Đăng nhập thành công");
    }

    public AuthResponse refresh(RefreshTokenRequest request) {
        Token refreshToken = tokenRepository.findByTokenValue(request.refreshToken())
                .filter(token -> !token.isRevoked() && !token.isExpired() && token.getTokenType() == TokenType.REFRESH)
                .orElseThrow(() -> new IllegalArgumentException("Refresh Token không hợp lệ"));
        Employee employee = refreshToken.getEmployee();
        if (!jwtService.isTokenValid(request.refreshToken(), employee)) {
            refreshToken.setExpired(true);
            tokenRepository.save(refreshToken);
            throw new IllegalArgumentException("Refresh Token đã hết hạn");
        }
        tokenRepository.findAllByEmployeeIdAndRevokedFalseAndExpiredFalse(employee.getId()).stream()
                .filter(token -> token.getTokenType() == TokenType.ACCESS)
                .forEach(token -> {
                    token.setRevoked(true);
                    token.setExpired(true);
                });
        String newAccessToken = jwtService.generateAccessToken(employee);
        tokenRepository.save(Token.builder().tokenValue(newAccessToken).tokenType(TokenType.ACCESS).revoked(false).expired(false).employee(employee).build());
        return new AuthResponse(newAccessToken, request.refreshToken(), "Cấp mới Access Token thành công");
    }

    public MessageResponse logout() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null) {
            Employee employee = employeeRepository.findByUsername(authentication.getName()).orElseThrow();
            revokeAllActiveTokens(employee);
        }
        SecurityContextHolder.clearContext();
        return new MessageResponse("Đăng xuất thành công");
    }

    private void revokeAllActiveTokens(Employee employee) {
        List<Token> activeTokens = tokenRepository.findAllByEmployeeIdAndRevokedFalseAndExpiredFalse(employee.getId());
        activeTokens.stream().forEach(token -> {
            token.setRevoked(true);
            token.setExpired(true);
        });
        tokenRepository.saveAll(activeTokens);
    }
}
