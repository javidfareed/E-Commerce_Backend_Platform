package com.scaler.productcatalogservice.config;

import com.scaler.productcatalogservice.dto.ProductDto;
import org.springframework.boot.cache.autoconfigure.RedisCacheManagerBuilderCustomizer;
import org.springframework.cache.annotation.CachingConfigurer;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.interceptor.CacheErrorHandler;
import org.springframework.cache.interceptor.LoggingCacheErrorHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.serializer.JacksonJsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;

import java.time.Duration;
import java.util.concurrent.ThreadLocalRandom;


@Configuration
@EnableCaching
public class CacheConfig implements CachingConfigurer {

    @Bean
    public RedisCacheManagerBuilderCustomizer redisCacheManagerBuilderCustomizer() {
        return builder -> builder
                .withCacheConfiguration("product",
                        RedisCacheConfiguration.defaultCacheConfig()
                                .prefixCacheNameWith("shopnest:")
                                .entryTtl(
                                        Duration.ofMinutes(10)
                                                .plusSeconds(ThreadLocalRandom.current().nextInt(60))
                                )
                                .serializeValuesWith(
                                        RedisSerializationContext.SerializationPair
                                                .fromSerializer(
                                                        new JacksonJsonRedisSerializer<>(ProductDto.class)
                                                )
                                )
                );
    }

    @Override
    public CacheErrorHandler errorHandler() {
        return new LoggingCacheErrorHandler();
    }
}

//Cache stampede: Multiple simultaneous requests find the same cache key empty and all query MySQL.
//Redis lock: Only one request gets permission to fetch the data and populate the cache. Others wait.
//Lock expiry: EX 10 ensures the lock automatically expires after 10 seconds if the owner crashes.
