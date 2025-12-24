package ssafy.project.alkkagi.user.repository;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import ssafy.project.alkkagi.user.entity.BlackListUser;

import java.util.List;

@Mapper
public interface BlackListUserMapper {

    void insert(BlackListUser blackListUser);

    boolean existsByUserIdAndIp(@Param("userId") Long userId, @Param("userIp") String userIp);

    boolean existsByIp(@Param("userIp") String userIp);

    List<BlackListUser> findByUserId(@Param("userId") Long userId);

    List<BlackListUser> findByIp(@Param("userIp") String userIp);

    void incrementBlackCount(@Param("userId") Long userId);
}
