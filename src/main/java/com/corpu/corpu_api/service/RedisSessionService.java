package com.corpu.corpu_api.service;

import java.time.Duration;
import java.time.Instant;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

@Service
public class RedisSessionService {

    private static final String KEY = "logged_in_users";
    private static final Duration TTL = Duration.ofMinutes(15);

    private final StringRedisTemplate redis;

    public RedisSessionService(StringRedisTemplate redis) {
        this.redis = redis;
    }

    public void register(String nip) {
        long expiryEpochMilli = Instant.now().plus(TTL).toEpochMilli();
        redis.opsForZSet().add(KEY, nip, expiryEpochMilli);
    }

    public long countActive() {
        long now = Instant.now().toEpochMilli();
        redis.opsForZSet().removeRangeByScore(KEY, 0, now);
        Long count = redis.opsForZSet().zCard(KEY);
        return count == null ? 0 : count;
    }

    public void remove(String nip) {
        redis.opsForZSet().remove(KEY, nip);
    }

    public boolean isActive(String nip) {
        Double score = redis.opsForZSet().score(KEY, nip);
        return score != null && score > Instant.now().toEpochMilli();
    }
}