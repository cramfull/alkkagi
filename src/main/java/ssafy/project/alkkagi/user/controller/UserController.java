package ssafy.project.alkkagi.user.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import ssafy.project.alkkagi.commons.dto.SuccessResponse;
import ssafy.project.alkkagi.user.dto.request.*;
import ssafy.project.alkkagi.user.dto.response.*;
import ssafy.project.alkkagi.user.service.UserService;
import ssafy.project.alkkagi.user.service.jwt.JwtTokenProvider;
import ssafy.project.alkkagi.user.service.security.CookieUtils;
import ssafy.project.alkkagi.user.service.security.CustomUserDetails;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final JwtTokenProvider jwtTokenProvider;

    @PostMapping("/signup")
    @ResponseStatus(HttpStatus.CREATED)
    public ResponseEntity<String> signup(@RequestBody UserSignupRequest userSignupRequest, HttpServletRequest request) {
        userService.signup(userSignupRequest, request);
        return ResponseEntity.status(HttpStatus.CREATED).body("회원가입 성공");
    }

    @PostMapping("/email-verification/send")
    @ResponseStatus(HttpStatus.CREATED)
    public ResponseEntity<String> sendEmailCode(@RequestBody Map<String, String> request) {
        userService.sendCodeToEmail(request.get("email"));
        return ResponseEntity.ok("인증번호가 발송되었습니다.");
    }

    @PostMapping("/login")
    @ResponseStatus(HttpStatus.OK)
    public SuccessResponse login(@RequestBody LocalLoginRequestDto requestDto, HttpServletRequest request, HttpServletResponse response) {
        AuthResultDto authResultDto = userService.login(requestDto, request, response);
        response.setHeader("Authorization", authResultDto.getAccessToken());
        CookieUtils.deleteTokenCookie(response); // 이미 RT 쿠키가 존재한다면 삭제
        CookieUtils.addTokenCookie(response, "refreshToken", authResultDto.getRefreshToken(), jwtTokenProvider.getRefreshTokenValidTime());

        return SuccessResponse.success("로그인에 성공했습니다.", authResultDto.getLocalLoginResponseDto());
    }

    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.OK)
    public SuccessResponse logout(@AuthenticationPrincipal CustomUserDetails customUserDetails, HttpServletResponse response) {
        Long userId = (customUserDetails != null) ? customUserDetails.getUserId() : null;
        userService.logout(userId);
        CookieUtils.deleteTokenCookie(response);
        return SuccessResponse.success("로그아웃에 성공했습니다.", null);
    }

    @PostMapping("/check/emails")
    @ResponseStatus(HttpStatus.OK)
    public SuccessResponse checkDuplicateEmail(@RequestBody CheckDuplicateEmailRequestDto checkDuplicateEmailRequestDto) {
        CheckDuplicateEmailResponseDto checkDuplicateEmailResponseDto = userService.isAvailableEmail(checkDuplicateEmailRequestDto);
        if (checkDuplicateEmailResponseDto.isAvailable()) {
            return SuccessResponse.success("사용가능한 이메일입니다.", checkDuplicateEmailResponseDto);
        } else {
            return SuccessResponse.success("이미 존재하는 이메일입니다.", checkDuplicateEmailResponseDto);
        }
    }

    @PostMapping("/check/nicknames")
    @ResponseStatus(HttpStatus.OK)
    public SuccessResponse checkDuplicateNickname(@RequestBody CheckDuplicateNicknameRequestDto checkDuplicateNicknameRequestDto) {
        CheckDuplicateNicknameResponseDto checkDuplicateNicknameResponseDto = userService.isAvailableNickname(checkDuplicateNicknameRequestDto);
        if (checkDuplicateNicknameResponseDto.isAvailable()) {
            return SuccessResponse.success("사용가능한 닉네임입니다.", checkDuplicateNicknameResponseDto);
        } else {
            return SuccessResponse.success("이미 존재하는 닉네임입니다.", checkDuplicateNicknameResponseDto);
        }
    }

    @GetMapping("/profiles")
    @ResponseStatus(HttpStatus.OK)
    public SuccessResponse getUserInfo(@AuthenticationPrincipal CustomUserDetails customUserDetails) {
        Long userId = (customUserDetails != null) ? customUserDetails.getUserId() : null;
        UserInfoResponseDto userInfoResponseDto = userService.getOneUserInfo(userId);
        return SuccessResponse.success("유저 정보 조회에 성공했습니다.", userInfoResponseDto);
    }

    @PutMapping("/profiles")
    @ResponseStatus(HttpStatus.OK)
    public SuccessResponse updateUserInfo(
            @AuthenticationPrincipal CustomUserDetails customUserDetails,
            @RequestBody UpdateUserInfoRequestDto updateUserInfoRequestDto) {
        Long userId = (customUserDetails != null) ? customUserDetails.getUserId() : null;
        UpdateUserInfoResponseDto updateUserInfoResponseDto = userService.updateUserInfo(userId, updateUserInfoRequestDto);
        return SuccessResponse.success("사용자 정보 수정에 성공했습니다.", updateUserInfoResponseDto);
    }

    @PostMapping("/profile-images")
    @ResponseStatus(HttpStatus.OK)
    public SuccessResponse uploadProfileImage(
            @AuthenticationPrincipal CustomUserDetails customUserDetails,
            @RequestPart("image") MultipartFile image
    ) {
        Long userId = (customUserDetails != null) ? customUserDetails.getUserId() : null;
        UpdateUserProfileImageResponseDto updateUserProfileImageResponseDto = userService.updateUserProfileImage(userId, image);
        return SuccessResponse.success("프로필 사진 수정에 성공했습니다.", updateUserProfileImageResponseDto);
    }

    @PutMapping("/profile-images")
    @ResponseStatus(HttpStatus.OK)
    public SuccessResponse deleteProfileImage(@AuthenticationPrincipal CustomUserDetails customUserDetails) {
        Long userId = (customUserDetails != null) ? customUserDetails.getUserId() : null;
        UpdateUserProfileImageResponseDto updateUserProfileImageResponseDto = userService.updateDefaultProfileImage(userId);
        return SuccessResponse.success("프로필 사진 삭제에 성공했습니다.", updateUserProfileImageResponseDto);
    }

    @GetMapping("/search/members")
    @ResponseStatus(HttpStatus.OK)
    public SuccessResponse searchUsersInGroupRoom(@RequestParam("content") String content) {
        ListSearchUserResponseDto listSearchUserResponseDto = userService.searchUserListByContent(content);
        return SuccessResponse.success("유저 조회에 성공했습니다.", listSearchUserResponseDto);
    }

    @GetMapping("/tier")
    @ResponseStatus(HttpStatus.OK)
    public SuccessResponse getUserTier(@AuthenticationPrincipal CustomUserDetails customUserDetails) {
        Long userId = customUserDetails.getUserId();
        UserTierResponseDto tierResponseDto = userService.getUserTier(userId);
        return SuccessResponse.success("유저 점수 조회 성공!", tierResponseDto);
    }

}
