package ssafy.project.alkkagi.user.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ssafy.project.alkkagi.commons.dto.SuccessResponse;
import ssafy.project.alkkagi.user.dto.request.LocalLoginRequestDto;
import ssafy.project.alkkagi.user.dto.request.UserSignupRequest;
import ssafy.project.alkkagi.user.dto.response.AuthResultDto;
import ssafy.project.alkkagi.user.dto.response.LocalLoginResponseDto;
import ssafy.project.alkkagi.user.service.UserService;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @PostMapping("/signup")
    @ResponseStatus(HttpStatus.CREATED)
    public ResponseEntity<String> signup(@RequestBody UserSignupRequest request) {
        userService.signup(request);
        return ResponseEntity.status(HttpStatus.CREATED).body("회원가입 성공");
    }

    @PostMapping("/login")
    @ResponseStatus(HttpStatus.OK)
    public SuccessResponse login(@RequestBody LocalLoginRequestDto requestDto, HttpServletRequest request, HttpServletResponse response) {
        AuthResultDto authResultDto = userService.login(requestDto, request, response);
        response.setHeader("Authorization", authResultDto.getAccessToken());
        return SuccessResponse.success("로그인에 성공했습니다.", authResultDto.getLocalLoginResponseDto());
    }

}
