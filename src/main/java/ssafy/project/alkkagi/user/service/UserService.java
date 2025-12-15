package ssafy.project.alkkagi.user.service;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ssafy.project.alkkagi.user.dto.request.LocalLoginRequestDto;
import ssafy.project.alkkagi.user.dto.request.UserSignupRequest;
import ssafy.project.alkkagi.user.dto.response.AuthResultDto;
import ssafy.project.alkkagi.user.dto.response.LocalLoginResponseDto;

public interface UserService {

    void signup(UserSignupRequest signupRequest);

    AuthResultDto login(LocalLoginRequestDto dto, HttpServletRequest request, HttpServletResponse response);

}
