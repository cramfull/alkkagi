package ssafy.project.alkkagi.user.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ssafy.project.alkkagi.user.entity.BlackListUser;
import ssafy.project.alkkagi.user.repository.BlackListUserMapper;
import ssafy.project.alkkagi.user.repository.UserMapper;

import java.time.LocalDateTime;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class SecurityService {

    private final RedisTemplate<String, String> redisTemplate;
    private final BlackListUserMapper blackListUserMapper;

    private static final String FAILED_ACCESS_PREFIX = "FAILED_ACCESS:";
    private static final int MAX_FAILED_ATTEMPTS = 10;
    private static final long BLOCK_DURATION_MINUTES = 10;

    /**
     * 잘못된 접근 기록
     */
    public void recordFailedAccess(Long userId, String ip, String reason) {
        String key = FAILED_ACCESS_PREFIX + userId + ":" + ip;

        // 현재 카운트 증가
        Long count = redisTemplate.opsForValue().increment(key);

        // 첫 번째 실패라면 TTL 설정
        if (count == 1) {
            redisTemplate.expire(key, BLOCK_DURATION_MINUTES, TimeUnit.MINUTES);
        }

        log.warn("Failed access recorded - UserId: {}, IP: {}, Count: {}, Reason: {}",
                userId, ip, count, reason);

        // 10번 이상이면 블랙리스트 추가
        if (count >= MAX_FAILED_ATTEMPTS) {
            addToBlackList(userId, ip, reason);
        }
    }

    /**
     * 블랙리스트에 추가
     */
    private void addToBlackList(Long userId, String ip, String reason) {
        // 이미 블랙리스트에 있는지 확인
        if (blackListUserMapper.existsByUserIdAndIp(userId, ip)) {
            log.warn("Already in blacklist - UserId: {}, IP: {}", userId, ip);
            return;
        }

        // 블랙리스트 추가
        BlackListUser blackListUser = BlackListUser.builder()
                .userId(userId)
                .userIp(ip)
                .blockedAt(LocalDateTime.now())
                .reason(reason)
                .build();

        blackListUserMapper.insert(blackListUser);

        // User의 blackCount 증가
        blackListUserMapper.incrementBlackCount(userId);

        // Redis 키 삭제 (이미 블랙리스트에 들어갔으므로)
        String key = FAILED_ACCESS_PREFIX + userId + ":" + ip;
        redisTemplate.delete(key);

        log.error("User added to blacklist - UserId: {}, IP: {}, Reason: {}", userId, ip, reason);
    }

    /**
     * IP가 블랙리스트에 있는지 확인
     */
    public boolean isBlacklistedIp(String ip) {
        return blackListUserMapper.existsByIp(ip);
    }

    /**
     * 사용자가 블랙리스트에 있는지 확인
     */
    public boolean isBlacklistedUser(Long userId, String ip) {
        return blackListUserMapper.existsByUserIdAndIp(userId, ip);
    }
}
