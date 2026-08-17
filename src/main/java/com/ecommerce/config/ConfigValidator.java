package com.ecommerce.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Slf4j
@Component
public class ConfigValidator implements ApplicationRunner {

    @Value("${spring.datasource.url:}")
    private String datasourceUrl;

    @Value("${spring.datasource.username:}")
    private String datasourceUsername;

    @Value("${spring.data.redis.host:}")
    private String redisHost;

    @Value("${spring.data.redis.port:0}")
    private int redisPort;

    @Value("${jwt.secret:}")
    private String jwtSecret;

    @Override
    public void run(ApplicationArguments args) throws Exception {
        log.info("========== 开始配置验证 ==========");

        validateDataSource();
        validateRedis();
        validateJwt();

        log.info("========== 配置验证通过 ==========");
    }

    private void validateDataSource() {
        if (!StringUtils.hasText(datasourceUrl)) {
            throw new IllegalStateException("数据库URL未配置，请设置spring.datasource.url或DB_URL环境变量");
        }
        if (!StringUtils.hasText(datasourceUsername)) {
            throw new IllegalStateException("数据库用户名未配置，请设置spring.datasource.username或DB_USERNAME环境变量");
        }
        log.info("数据库配置验证通过");
    }

    private void validateRedis() {
        if (!StringUtils.hasText(redisHost)) {
            throw new IllegalStateException("Redis主机未配置，请设置spring.data.redis.host或REDIS_HOST环境变量");
        }
        if (redisPort <= 0 || redisPort > 65535) {
            throw new IllegalStateException("Redis端口配置无效，请设置有效的spring.data.redis.port或REDIS_PORT环境变量");
        }
        log.info("Redis配置验证通过: {}:{}", redisHost, redisPort);
    }

    private void validateJwt() {
        if (!StringUtils.hasText(jwtSecret)) {
            throw new IllegalStateException("JWT密钥未配置，请设置jwt.secret环境变量");
        }
        if (jwtSecret.length() < 32) {
            log.warn("JWT密钥长度较短，建议至少32个字符，当前长度: {}", jwtSecret.length());
        } else {
            log.info("JWT配置验证通过");
        }
    }
}