package com.myblog.common.utils;

import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

@Component
public class RedisChunkCacheUtil {

    // key前缀
    private static final String CACHE_KEY_PREFIX = "blog:file:chunk:";
    @Resource
    private RedisTemplate<String, byte[]> redisTemplate;
    @Value("${blog.file.cache-expire-minutes}")
    private long cacheExpireMinutes;

    // 生成key: 前缀 + 文件hash + 分片范围
    public String generateCacheKey(String fileHash, long start, long end) {
        return CACHE_KEY_PREFIX + fileHash + "_" + start + "_" + end;
    }

    // 写入缓存
    public void setChunkToCache(String cacheKey, byte[] chunkBytes) {
        redisTemplate.opsForValue().set(
                cacheKey,
                chunkBytes,
                cacheExpireMinutes,
                TimeUnit.MINUTES
        );
    }

    // 读取缓存
    public byte[] getChunkFromCache(String cacheKey) {
        return redisTemplate.opsForValue().get(cacheKey);
    }

    // 判断是否在缓存中
    public boolean isChunkCached(String cacheKey) {
        return Boolean.TRUE.equals(redisTemplate.hasKey(cacheKey));
    }
}
