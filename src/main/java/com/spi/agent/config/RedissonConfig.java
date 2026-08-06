package com.spi.agent.config;

import org.redisson.Redisson;
import org.redisson.api.RedissonClient;
import org.redisson.config.Config;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Redisson 客户端配置。
 *
 * <p>当前 Demo 使用单节点 Redis，主要用于任务提交分布式锁和任务取消标记。</p>
 */
@Configuration
public class RedissonConfig {
    /**
     * Redis 地址，配置格式示例：redis://127.0.0.1:6379。
     */
    @Value("${agent.redis.address}")
    private String redisAddress;

    /**
     * 创建 RedissonClient Bean。
     *
     * @return Redisson 客户端，Spring 容器销毁时会自动调用 shutdown
     */
    @Bean(destroyMethod = "shutdown")
    public RedissonClient redissonClient() {
        Config config = new Config();
        config.useSingleServer().setAddress(redisAddress);
        return Redisson.create(config);
    }
}
