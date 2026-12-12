package com.example.createcustomagentspringboot;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.serializer.GenericJacksonJsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;
import tools.jackson.databind.jsontype.BasicPolymorphicTypeValidator;

import java.time.Duration;

@Configuration
@ConditionalOnProperty(name = "spring.cache.type", havingValue = "redis", matchIfMissing = true)
public class ProductRedisCacheConfig {

	@Bean
	RedisCacheManager redisCacheManager(
			RedisConnectionFactory connectionFactory,
			@Value("${spring.cache.redis.time-to-live:10m}") Duration cacheTtl) {
		org.springframework.data.redis.cache.RedisCacheConfiguration cacheConfiguration =
				org.springframework.data.redis.cache.RedisCacheConfiguration.defaultCacheConfig()
						.entryTtl(cacheTtl)
						.serializeValuesWith(RedisSerializationContext.SerializationPair
								.fromSerializer(GenericJacksonJsonRedisSerializer.builder()
										.enableDefaultTyping(BasicPolymorphicTypeValidator.builder()
												.allowIfSubType("com.example.createcustomagentspringboot.product.")
												.allowIfSubType("java.util.ArrayList")
												.allowIfSubType("java.math.")
												.build())
										.build()));

		return RedisCacheManager.builder(connectionFactory)
				.cacheDefaults(cacheConfiguration)
				.build();
	}
}
