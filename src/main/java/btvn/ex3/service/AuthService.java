package btvn.ex3.service;

import btvn.ex3.dto.LoginRequest;
import btvn.ex3.dto.LoginResponse;
import btvn.ex3.dto.RefreshTokenRequest;
import btvn.ex3.entity.AppUser;
import btvn.ex3.entity.UserToken;
import btvn.ex3.repository.AppUserRepository;
import btvn.ex3.repository.UserTokenRepository;
import btvn.ex3.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final AppUserRepository appUserRepository;
    private final UserTokenRepository userTokenRepository;
    private final JwtUtil jwtUtil;

    public LoginResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
        );

        String username = authentication.getName();
        String accessToken = jwtUtil.generateAccessToken(username);
        String refreshToken = jwtUtil.generateRefreshToken(username);

        AppUser user = appUserRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        // Save refresh token to database
        UserToken userToken = new UserToken();
        userToken.setRefreshToken(refreshToken);
        userToken.setIsRevoked(false);
        userToken.setIsExpired(false);
        userToken.setUser(user);
        userTokenRepository.save(userToken);

        return new LoginResponse(accessToken, refreshToken);
    }

    public String refreshToken(RefreshTokenRequest request) {
        String refreshToken = request.getRefreshToken();

        if (!jwtUtil.validateToken(refreshToken)) {
            throw new RuntimeException("Invalid refresh token");
        }

        UserToken userToken = userTokenRepository.findByRefreshToken(refreshToken)
                .orElseThrow(() -> new RuntimeException("Refresh token not found"));

        if (userToken.getIsRevoked() || userToken.getIsExpired()) {
            throw new RuntimeException("Refresh token is revoked or expired");
        }

        String username = jwtUtil.extractUsername(refreshToken);
        return jwtUtil.generateAccessToken(username);
    }

    @Transactional
    public void logout(String username) {
        AppUser user = appUserRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        List<UserToken> activeTokens = userTokenRepository.findByUserAndIsRevokedFalse(user);
        activeTokens.forEach(token -> token.setIsRevoked(true));
        userTokenRepository.saveAll(activeTokens);
    }
}
