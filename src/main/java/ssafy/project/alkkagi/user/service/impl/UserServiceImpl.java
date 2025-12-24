package ssafy.project.alkkagi.user.service.impl;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import ssafy.project.alkkagi.commons.constant.Constant;
import ssafy.project.alkkagi.commons.exception.CustomException;
import ssafy.project.alkkagi.commons.exception.ErrorCode;
import ssafy.project.alkkagi.commons.utils.S3Service;
import ssafy.project.alkkagi.user.dto.request.*;
import ssafy.project.alkkagi.user.dto.response.*;
import ssafy.project.alkkagi.user.entity.User;
import ssafy.project.alkkagi.user.repository.UserMapper;
import ssafy.project.alkkagi.user.service.UserService;
import ssafy.project.alkkagi.user.service.jwt.JwtTokenProvider;
import ssafy.project.alkkagi.user.service.jwt.RedisJwtService;
import ssafy.project.alkkagi.user.service.security.CustomUserDetails;

import java.time.Duration;
import java.util.List;

@Service
@Transactional
@RequiredArgsConstructor
@Slf4j
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;
    private final AuthenticationManager authenticationManager;
    private final S3Service s3Service;
    private final RedisJwtService redisJwtService;
    private final MailService mailService;
    private final RedisTemplate<String, String> redisTemplate;
    private final SecurityService securityService;


    @Override
    public void signup(UserSignupRequest signupRequest, HttpServletRequest request) {
        String ip = jwtTokenProvider.getIpFromRequest(request);

        // [추가] IP 블랙리스트 체크
        if (securityService.isBlacklistedIp(ip)) {
            log.warn("블랙리스트 유저가 회원가입을 시도하고 있습니다. : {}", ip);
            throw new CustomException("해당 IP는 차단되었습니다. 관리자에게 문의하세요.", ErrorCode.FORBIDDEN);
        }

        // Redis에서 인증번호 확인
        String savedCode = redisTemplate.opsForValue().get("EMAIL:" + signupRequest.getEmail());

        if (savedCode == null) {
            throw new CustomException("인증번호가 만료되었거나 발송되지 않았습니다.", ErrorCode.UNAUTHORIZED);
        }
        if (!savedCode.equals(signupRequest.getAuthCode())) {
            throw new CustomException("인증번호가 일치하지 않습니다.", ErrorCode.UNAUTHORIZED);
        }

        // 기존 중복 체크 및 저장 로직
        String encryptedPassword = passwordEncoder.encode(signupRequest.getPassword());
        User user = signupRequest.toEntity(encryptedPassword);
        userMapper.signup(user);

        // 성공 시 인증번호 삭제
        redisTemplate.delete("EMAIL:" + signupRequest.getEmail());
    }

    @Override
    public void logout(Long userId) {
        redisJwtService.delete(userId);
    }

    @Override
    public AuthResultDto login(LocalLoginRequestDto dto, HttpServletRequest request, HttpServletResponse response) {

        User user = null;

        user = userMapper.findByEmail(dto.getEmail())
                .orElseThrow(() -> new CustomException("존재하는 이메일이 없습니다.", ErrorCode.INVALID_LOGIN_CREDENTIALS));

        if (!passwordEncoder.matches(dto.getPassword(), user.getPassword())) {
            throw new CustomException("비밀번호가 일치하지 않습니다.", ErrorCode.INVALID_LOGIN_CREDENTIALS);
        }

        // 이 부분이, email, pwd로 토큰을 만들고
        UsernamePasswordAuthenticationToken usernamePasswordAuthenticationToken
                = new UsernamePasswordAuthenticationToken(dto.getEmail(), dto.getPassword());

        // 토큰을 이용해서 securityFilterChain에서 검사를해서 만들고
        Authentication authentication = authenticationManager.authenticate(usernamePasswordAuthenticationToken);

        String ip = jwtTokenProvider.getIpFromRequest(request);
        // 아래에서 토큰을 authentication 기반으로 만든다,
        String accessToken = jwtTokenProvider.createAccessToken(authentication, ip);
        String refreshToken = jwtTokenProvider.createRefreshToken(authentication, ip);

        CustomUserDetails customUserDetails = (CustomUserDetails) authentication.getPrincipal();
        redisJwtService.save(customUserDetails.getUserId(), refreshToken, ip); // redist에 rt저장

        user = userMapper.findById(((CustomUserDetails) authentication.getPrincipal()).getUserId())
                .orElseThrow(() -> new CustomException("해당 유저가 존재하지 않습니다", ErrorCode.ACCESS_DENIED));

        return AuthResultDto.builder()
                .localLoginResponseDto(LocalLoginResponseDto.from(user))
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public CheckDuplicateEmailResponseDto isAvailableEmail(CheckDuplicateEmailRequestDto checkDuplicateEmailRequestDto) {

        boolean result = userMapper.existsByEmail(checkDuplicateEmailRequestDto.getEmail());
        CheckDuplicateEmailResponseDto responseDto = null;

        if (result) {
            responseDto = new CheckDuplicateEmailResponseDto(false);
        } else {
            responseDto = new CheckDuplicateEmailResponseDto(true);
        }

        return responseDto;
    }

    @Override
    @Transactional(readOnly = true)
    public CheckDuplicateNicknameResponseDto isAvailableNickname(CheckDuplicateNicknameRequestDto checkDuplicateNicknameRequestDto) {
        boolean result = userMapper.existsByNickname(checkDuplicateNicknameRequestDto.getNickname());
        CheckDuplicateNicknameResponseDto responseDto = null;

        if (result) {
            responseDto = new CheckDuplicateNicknameResponseDto(false);
        } else {
            responseDto = new CheckDuplicateNicknameResponseDto(true);
        }

        return responseDto;
    }

    @Override
    @Transactional(readOnly = true)
    public UserInfoResponseDto getOneUserInfo(Long userId) {
        User user = userMapper.findById(userId)
                .orElseThrow(() -> new CustomException("해당 유저가 존재하지 않습니다.", ErrorCode.USER_NOT_FOUND));

        return UserInfoResponseDto.from(user);
    }

    @Override
    public UpdateUserInfoResponseDto updateUserInfo(Long userId, UpdateUserInfoRequestDto updateUserInfoRequestDto) {

        User user = userMapper.findById(userId)
                .orElseThrow(() -> new CustomException("해당 유저가 존재하지 않습니다.", ErrorCode.USER_NOT_FOUND));

        if (userMapper.existsByNickname(updateUserInfoRequestDto.getNickname())) {
            throw new CustomException("이미 존재하는 닉네임입니다.", ErrorCode.ALREADY_EXISTS_NICKNAME);
        }
        user.updateUserInfo(updateUserInfoRequestDto.getNickname(), updateUserInfoRequestDto.getDescription());
        userMapper.updateUserInfo(user);
        return UpdateUserInfoResponseDto.from(user);
    }

    @Override
    public UpdateUserProfileImageResponseDto updateUserProfileImage(Long userId, MultipartFile image) {

        User user = userMapper.findById(userId)
                .orElseThrow(() -> new CustomException("해당 유저가 존재하지 않습니다.", ErrorCode.USER_NOT_FOUND));

        String newImageUrl = s3Service.uploadProfileImage(image, userId);

        user.updateProfileImage(newImageUrl);
        userMapper.updateProfileImage(userId, newImageUrl);
        return UpdateUserProfileImageResponseDto.from(newImageUrl);
    }

    @Override
    public UpdateUserProfileImageResponseDto updateDefaultProfileImage(Long userId) {

        User user = userMapper.findById(userId)
                .orElseThrow(() -> new CustomException("해당 유저가 존재하지 않습니다.", ErrorCode.USER_NOT_FOUND));

        user.updateProfileImage(Constant.DEFAULT_USER_IMAGE_URL);
        userMapper.updateProfileImage(userId, Constant.DEFAULT_USER_IMAGE_URL);
        return UpdateUserProfileImageResponseDto.from(Constant.DEFAULT_USER_IMAGE_URL);
    }

    @Override
    @Transactional(readOnly = true)
    public ListSearchUserResponseDto searchUserListByContent(String content) {

        if (content.isEmpty()) {
            throw new CustomException("빈값은 검색할 수 없습니다.", ErrorCode.SEARCH_EMPTY_CONTENT);
        }

        if (content.length() > Constant.SEARCH_CONTENT_LIMIT) {
            throw new CustomException(String.format("회원 검색 길이는 %d자 이상 검색할 수 없습니다.", Constant.SEARCH_CONTENT_LIMIT), ErrorCode.SEARCH_CONTENT_LENGTH_OVER);
        }

        if (!content.matches(Constant.INVALID_SEARCH_CONTENT)) {
            throw new CustomException("검색어에 특수문자를 포함할 수 없습니다.", ErrorCode.INVALID_PARAMETER);
        }

        // IgnoreCase -> 대소문자 구별 X 모두 나타냄
        List<SearchUserResponseDto> users = userMapper.findByEmailContainingIgnoreCase(content).stream()
                .map(SearchUserResponseDto::from)
                .toList();

        return new ListSearchUserResponseDto(users);
    }

    @Override
    public UserTierResponseDto getUserTier(Long userId) {
        Long totalScore = userMapper.calculateUserTierScore(userId);
        return new UserTierResponseDto(userId, totalScore);
    }

    @Override
    public void sendCodeToEmail(String email) {
        if (userMapper.findByEmail(email).isPresent()) {
            throw new CustomException("이미 존재하는 이메일입니다.", ErrorCode.UNAUTHORIZED);
        }

        String authCode = String.valueOf((int) (Math.random() * 899999) + 100000);

        redisTemplate.opsForValue().set(
                "EMAIL:" + email,
                authCode,
                Duration.ofSeconds(Constant.AUTH_CODE_EXPIRATION)
        );

        // [수정된 부분] MailService의 파라미터에 맞춰 호출
        mailService.sendEmail(email, "[Alkkagi] 회원가입 이메일 인증번호입니다.", authCode);
    }


}
