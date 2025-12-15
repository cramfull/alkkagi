package ssafy.project.alkkagi.user.service.impl;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ssafy.project.alkkagi.commons.exception.CustomException;
import ssafy.project.alkkagi.commons.exception.ErrorCode;
import ssafy.project.alkkagi.user.dto.request.LocalLoginRequestDto;
import ssafy.project.alkkagi.user.dto.request.UserSignupRequest;
import ssafy.project.alkkagi.user.dto.response.AuthResultDto;
import ssafy.project.alkkagi.user.dto.response.LocalLoginResponseDto;
import ssafy.project.alkkagi.user.entity.User;
import ssafy.project.alkkagi.user.repository.UserMapper;
import ssafy.project.alkkagi.user.service.UserService;
import ssafy.project.alkkagi.user.service.jwt.JwtTokenProvider;
import ssafy.project.alkkagi.user.service.security.CustomUserDetails;

@Service
@Transactional
@RequiredArgsConstructor
@Slf4j
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;
    private final AuthenticationManager authenticationManager;

    @Override
    public void signup(UserSignupRequest signupRequest) {
        if (userMapper.findByEmail(signupRequest.getEmail()).isPresent()) {
            throw new RuntimeException("이미 존재하는 이메일입니다.");
        }

        String encryptedPassword = passwordEncoder.encode(signupRequest.getPassword());

        User user = signupRequest.toEntity(encryptedPassword);

        // 4. DB 저장
        userMapper.signup(user);
    }

    @Override
    public AuthResultDto login(LocalLoginRequestDto dto, HttpServletRequest request, HttpServletResponse response) {

        User user = null;

        user = userMapper.findByEmail(dto.getEmail())
                .orElseThrow(() -> new CustomException("존재하는 이메일이 없습니다.", ErrorCode.INVALID_LOGIN_CREDENTIALS));

        if(!passwordEncoder.matches(dto.getPassword(), user.getPassword())) {
            throw new CustomException("비밀번호가 일치하지 않습니다.", ErrorCode.INVALID_LOGIN_CREDENTIALS);
        }

        // 이 부분이, email, pwd로 토큰을 만들고
        UsernamePasswordAuthenticationToken usernamePasswordAuthenticationToken
                = new UsernamePasswordAuthenticationToken(dto.getEmail(), dto.getPassword());

        // 토큰을 이용해서 securityFilterChain에서 검사를해서 만들고
        Authentication authentication = authenticationManager.authenticate(usernamePasswordAuthenticationToken);

        String ip = jwtTokenProvider.getIpFromRequest(request);
        // 아래에서 토큰을 authentication 기반으로 만든다,
        String accessToken = jwtTokenProvider.createAccessToken(authentication, ip); // rt 안씀

        user = userMapper.findById(((CustomUserDetails) authentication.getPrincipal()).getUserId())
                .orElseThrow(() -> new CustomException("해당 유저가 존재하지 않습니다", ErrorCode.ACCESS_DENIED));

        return AuthResultDto.builder()
                .localLoginResponseDto(LocalLoginResponseDto.from(user))
                .accessToken(accessToken)
                .build();
    }

}
