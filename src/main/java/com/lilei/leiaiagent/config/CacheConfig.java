package com.lilei.leiaiagent.config;

import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;
import org.springframework.data.redis.serializer.StringRedisSerializer;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

/**
 * Redis缓存配置
 * 
 * @author lilei
 */
@Configuration
@EnableCaching
public class CacheConfig {
    
    /**
     * 配置Redis缓存管理器
     */
    @Bean
    public CacheManager cacheManager(RedisConnectionFactory factory) {
        // 默认缓存配置（1小时）
        RedisCacheConfiguration defaultConfig = RedisCacheConfiguration.defaultCacheConfig()
                .entryTtl(Duration.ofHours(1))
                .serializeKeysWith(RedisSerializationContext.SerializationPair
                        .fromSerializer(new StringRedisSerializer()))
                .serializeValuesWith(RedisSerializationContext.SerializationPair
                        .fromSerializer(new GenericJackson2JsonRedisSerializer()))
                .disableCachingNullValues();
        
        // 针对不同缓存的个性化配置
        Map<String, RedisCacheConfiguration> cacheConfigurations = new HashMap<>();
        
        // 地理编码缓存：7天
        cacheConfigurations.put("geocode", defaultConfig.entryTtl(Duration.ofDays(7)));
        
        // 天气缓存：3小时
        cacheConfigurations.put("weather", defaultConfig.entryTtl(Duration.ofHours(3)));
        
        // 景点缓存：24小时
        cacheConfigurations.put("attractions", defaultConfig.entryTtl(Duration.ofHours(24)));
        
        // 餐厅缓存：12小时
        cacheConfigurations.put("restaurants", defaultConfig.entryTtl(Duration.ofHours(12)));
        
        // 酒店缓存：12小时
        cacheConfigurations.put("hotels", defaultConfig.entryTtl(Duration.ofHours(12)));
        
        // 路径规划缓存：6小时
        cacheConfigurations.put("routes", defaultConfig.entryTtl(Duration.ofHours(6)));
        
        return RedisCacheManager.builder(factory)
                .cacheDefaults(defaultConfig)
                .withInitialCacheConfigurations(cacheConfigurations)
                .build();
    }
}
