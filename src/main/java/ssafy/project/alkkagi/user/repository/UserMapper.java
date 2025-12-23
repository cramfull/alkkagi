package ssafy.project.alkkagi.user.repository;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import ssafy.project.alkkagi.user.entity.User;
import ssafy.project.alkkagi.user.entity.UserRole;

import java.util.List;
import java.util.Optional;
import ssafy.project.alkkagi.user.entity.UserRole;

// C R U D(사용자 삭제 SOFT DELETE)
@Mapper
public interface UserMapper {

    void signup(User user);

    Optional<User> findByEmail(String email);

    UserRole findUserRoleById(Long id);

    // 이메일 중복 확인 (존재하면 true, 아니면 false)
    boolean existsByEmail(String email);

    // 닉네임 중복 확인 (존재하면 true, 아니면 false)
    boolean existsByNickname(String nickname);

    // ID로 회원 조회
    Optional<User> findById(Long id);

    List<User> findByEmailContainingIgnoreCase(String content);

    void updateUserInfo(User user);

    // 2. 프로필 이미지 수정 (이미지 URL만 변경)
    void updateProfileImage(@Param("id") Long id, @Param("profileImage") String profileImage);

    Long calculateUserTierScore(Long userId);
}