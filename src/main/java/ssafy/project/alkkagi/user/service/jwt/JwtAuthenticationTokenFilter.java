package ssafy.project.alkkagi.user.service.jwt;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import ssafy.project.alkkagi.commons.exception.CustomException;
import ssafy.project.alkkagi.commons.exception.ErrorCode;
import ssafy.project.alkkagi.user.service.security.CustomUserDetails;

import java.io.IOException;
import java.util.Collection;
import java.util.Collections;
import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class JwtAuthenticationTokenFilter extends OncePerRequestFilter {

    private static final int BEARER_PREFIX_COUNT = 7;

    private final JwtTokenProvider jwtTokenProvider;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {

        log.info("[REQUEST] IP: {} | Method: {} | URI: {}", jwtTokenProvider.getIpFromRequest(request), request.getMethod(), request.getRequestURI());

        String authHeader = request.getHeader("Authorization");
        String accessToken = null;

        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            accessToken = authHeader.substring(BEARER_PREFIX_COUNT);
        }

        try {
            if (accessToken != null) {
                jwtTokenProvider.isValidateToken(accessToken);
                authenticateWithAccessToken(accessToken, request);
                filterChain.doFilter(request, response);
                return;
            }
        } catch (Exception e) {
            log.error("JWT Filter Error : {}", e.getMessage());
        }
        filterChain.doFilter(request, response);
    }

    private void authenticateWithAccessToken(String accessToken, HttpServletRequest request) {
        Map<String, String> token = jwtTokenProvider.extractToken(accessToken, "ip", "role");

        String ip = token.get("ip");
        String currentIp = jwtTokenProvider.getIpFromRequest(request);

        if (ip == null || !ip.equals(currentIp)) {
            log.warn("IP mismatch - Token IP: {}, Request IP: {}", ip, currentIp);
            throw new CustomException("IP 불일치", ErrorCode.ACCESS_DENIED);
        }

        Long userId = Long.valueOf(token.get("subject"));
        String role = token.get("role");
        Collection<? extends GrantedAuthority> authorities = (role != null && !role.isEmpty())
                ? Collections.singletonList(new SimpleGrantedAuthority(role))
                : Collections.emptyList();

        // 로그아웃 검증

        CustomUserDetails principal = new CustomUserDetails(userId, userId.toString(), "", authorities);
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(principal, null, authorities)
        );

        log.info("Authenticated with Access Token - User: {}, IP: {}", userId, ip);
    }

}

