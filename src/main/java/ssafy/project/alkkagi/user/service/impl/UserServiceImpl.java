package ssafy.project.alkkagi.user.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ssafy.project.alkkagi.user.dto.request.UserSignupRequest;
import ssafy.project.alkkagi.user.entity.User;
import ssafy.project.alkkagi.user.repository.UserMapper;
import ssafy.project.alkkagi.user.service.UserService;

@Service
@Transactional
@RequiredArgsConstructor
@Slf4j
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;

    @Override
    public void signup(UserSignupRequest signupRequest) {
        if (userMapper.findByEmail(signupRequest.getEmail()).isPresent()) {
            throw new RuntimeException("이미 존재하는 이메일입니다.");
        }

        // 2. 비밀번호 암호화 (현업 필수, 여기서는 더미 로직으로 대체)
        // String encryptedPassword = passwordEncoder.encode(request.getPassword());
        String encryptedPassword = signupRequest.getPassword(); // 실제로는 암호화 해야 함

        // 3. DTO -> Entity 변환
        User user = signupRequest.toEntity(encryptedPassword);

        // 4. DB 저장
        userMapper.signup(user);
    }
}
