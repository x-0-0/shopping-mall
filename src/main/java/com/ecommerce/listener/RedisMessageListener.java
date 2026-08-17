package com.ecommerce.listener;

import com.ecommerce.mq.MessageConsumer;
import com.ecommerce.mq.MessageProducer;
import com.ecommerce.mq.RedisMessageQueue;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.core.annotation.Order;

import javax.annotation.Resource;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

@Slf4j
@Component
@Order(200)
public class RedisMessageListener implements CommandLineRunner {

    @Resource
    private RedisMessageQueue redisMessageQueue;

    @Resource
    private MessageConsumer messageConsumer;

    private final ThreadPoolExecutor executorService = new ThreadPoolExecutor(
            8,
            16,
            60L,
            TimeUnit.SECONDS,
            new LinkedBlockingQueue<>(1000),
            r -> {
                Thread t = new Thread(r, "mq-consumer");
                t.setDaemon(true);
                t.setPriority(Thread.NORM_PRIORITY);
                return t;
            },
            new ThreadPoolExecutor.CallerRunsPolicy()
    );

    private volatile boolean running = true;

    @Override
    public void run(String... args) {
        log.info("启动Redis消息队列监听器...");

        startSmsListener();
        startOrderNotifyListener();
        startPointsListener();
        startLogisticsListener();

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            log.info("关闭Redis消息队列监听器...");
            running = false;
            executorService.shutdown();
        }));
    }

    private void startSmsListener() {
        executorService.submit(() -> {
            while (running) {
                try {
                    Object message = redisMessageQueue.receive(MessageProducer.QUEUE_SMS, 5, TimeUnit.SECONDS);
                    if (message instanceof MessageProducer.SmsMessage) {
                        messageConsumer.consumeSmsMessage((MessageProducer.SmsMessage) message);
                    }
                } catch (Exception e) {
                    log.warn("短信消息监听异常", e);
                    try {
                        Thread.sleep(1000);
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        break;
                    }
                }
            }
            log.info("短信消息监听器已停止");
        });
    }

    private void startOrderNotifyListener() {
        executorService.submit(() -> {
            while (running) {
                try {
                    Object message = redisMessageQueue.receive(MessageProducer.QUEUE_ORDER_NOTIFY, 5, TimeUnit.SECONDS);
                    if (message instanceof MessageProducer.OrderNotifyMessage) {
                        messageConsumer.consumeOrderNotifyMessage((MessageProducer.OrderNotifyMessage) message);
                    }
                } catch (Exception e) {
                    log.warn("订单通知消息监听异常", e);
                    try {
                        Thread.sleep(1000);
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        break;
                    }
                }
            }
            log.info("订单通知消息监听器已停止");
        });
    }

    private void startPointsListener() {
        executorService.submit(() -> {
            while (running) {
                try {
                    Object message = redisMessageQueue.receive(MessageProducer.QUEUE_POINTS, 5, TimeUnit.SECONDS);
                    if (message instanceof MessageProducer.PointsMessage) {
                        messageConsumer.consumePointsMessage((MessageProducer.PointsMessage) message);
                    }
                } catch (Exception e) {
                    log.warn("积分消息监听异常", e);
                    try {
                        Thread.sleep(1000);
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        break;
                    }
                }
            }
            log.info("积分消息监听器已停止");
        });
    }

    private void startLogisticsListener() {
        executorService.submit(() -> {
            while (running) {
                try {
                    Object message = redisMessageQueue.receive(MessageProducer.QUEUE_LOGISTICS, 5, TimeUnit.SECONDS);
                    if (message instanceof MessageProducer.LogisticsMessage) {
                        messageConsumer.consumeLogisticsMessage((MessageProducer.LogisticsMessage) message);
                    }
                } catch (Exception e) {
                    log.warn("物流同步消息监听异常", e);
                    try {
                        Thread.sleep(1000);
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        break;
                    }
                }
            }
            log.info("物流同步消息监听器已停止");
        });
    }
}
