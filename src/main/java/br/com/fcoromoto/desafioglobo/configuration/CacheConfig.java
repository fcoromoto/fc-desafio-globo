package br.com.fcoromoto.desafioglobo.configuration;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

import br.com.fcoromoto.desafioglobo.dto.UsuarioResponseDTO;
import br.com.fcoromoto.desafioglobo.model.assinatura.Assinatura;
import br.com.fcoromoto.desafioglobo.model.usuario.Usuario;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;

import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.serializer.RedisSerializationContext;
import org.springframework.data.redis.serializer.RedisSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import br.com.fcoromoto.desafioglobo.dto.AssinaturaResponse;

@Configuration
@EnableCaching
public class CacheConfig {

    @Bean
    public ObjectMapper cacheObjectMapper() {
        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        return mapper;
    }

    @Bean
    public RedisCacheManager cacheManager(RedisConnectionFactory connectionFactory, ObjectMapper cacheObjectMapper) {

        // default
        var defaultSerializer = new JacksonRedisSerializer<>(Object.class, cacheObjectMapper);
        var defaultConfig = RedisCacheConfiguration.defaultCacheConfig()
                .entryTtl(Duration.ofMinutes(5))
                .serializeKeysWith(RedisSerializationContext.SerializationPair.fromSerializer(new StringRedisSerializer()))
                .serializeValuesWith(RedisSerializationContext.SerializationPair.fromSerializer(defaultSerializer));

        // assinatura ativa
        var assinaturaSerializer = new JacksonRedisSerializer<>(AssinaturaResponse.class, cacheObjectMapper);
        var assinaturaConfig = RedisCacheConfiguration.defaultCacheConfig()
                .entryTtl(Duration.ofMinutes(5))
                .serializeKeysWith(RedisSerializationContext.SerializationPair.fromSerializer(new StringRedisSerializer()))
                .serializeValuesWith(RedisSerializationContext.SerializationPair.fromSerializer(assinaturaSerializer));

        // usuario
        var usuarioSerializer = new JacksonRedisSerializer<>(UsuarioResponseDTO.class, cacheObjectMapper);
        var usuarioConfig = RedisCacheConfiguration.defaultCacheConfig()
                .entryTtl(Duration.ofHours(2))
                .serializeKeysWith(RedisSerializationContext.SerializationPair.fromSerializer(new StringRedisSerializer()))
                .serializeValuesWith(RedisSerializationContext.SerializationPair.fromSerializer(usuarioSerializer));


        Map<String, RedisCacheConfiguration> initialConfigs = new HashMap<>();
        initialConfigs.put("assinaturaAtiva", assinaturaConfig);
        initialConfigs.put("usuario", usuarioConfig);

        return RedisCacheManager.builder(connectionFactory)
                .cacheDefaults(defaultConfig)
                .withInitialCacheConfigurations(initialConfigs)
                .transactionAware()
                .build();
    }
}
