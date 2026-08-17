package com.ecommerce.listener;

import com.ecommerce.cache.CachePreheatService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

@Slf4j
@Component
@Order(100)
public class CachePreheatListener implements ApplicationRunner {

    @Resource
    private CachePreheatService cachePreheatService;

    @Override
    public void run(ApplicationArguments args) {
        log.info("应用启动完成，开始缓存预热...");
        try {
            new Thread(() -> {
                try {
                    cachePreheatService.preheatAll();
                } catch (Exception e) {
                    log.error("缓存预热异常", e);
                }
            }, "cache-preheat-thread").start();
        } catch (Exception e) {
            log.error("启动缓存预热线程失败", e);
        }
    }
}
