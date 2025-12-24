package ssafy.project.alkkagi.user.service;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.multipart.MultipartFile;
import ssafy.project.alkkagi.user.dto.request.*;
import ssafy.project.alkkagi.user.dto.response.*;

public interface UserService {

    void signup(UserSignupRequest signupRequest, HttpServletRequest request);

    void logout(Long userId);

    void sendCodeToEmail(String email);

    AuthResultDto login(LocalLoginRequestDto dto, HttpServletRequest request, HttpServletResponse response);

    CheckDuplicateEmailResponseDto isAvailableEmail(CheckDuplicateEmailRequestDto checkDuplicateEmailRequestDto);

    CheckDuplicateNicknameResponseDto isAvailableNickname(CheckDuplicateNicknameRequestDto checkDuplicateNicknameRequestDto);

    UserInfoResponseDto getOneUserInfo(Long userId);

    UpdateUserInfoResponseDto updateUserInfo(Long userId, UpdateUserInfoRequestDto updateUserInfoRequestDto);

    UpdateUserProfileImageResponseDto updateUserProfileImage(Long userId, MultipartFile image);

    UpdateUserProfileImageResponseDto updateDefaultProfileImage(Long userId);

    ListSearchUserResponseDto searchUserListByContent(String content);

    UserTierResponseDto getUserTier(Long userId);
}
