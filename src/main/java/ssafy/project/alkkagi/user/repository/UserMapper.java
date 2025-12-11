package ssafy.project.alkkagi.user.repository;

import org.apache.ibatis.annotations.Mapper;
import ssafy.project.alkkagi.user.entity.User;

import java.util.Optional;

// C R U D(사용자 삭제 SOFT DELETE)
@Mapper
public interface UserMapper {

    void signup(User user);

    Optional<User> findByEmail(String email);
}
