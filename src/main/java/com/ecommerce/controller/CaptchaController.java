package com.ecommerce.controller;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.imageio.ImageIO;
import javax.servlet.http.HttpServletResponse;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@RestController
@RequestMapping("/captcha")
public class CaptchaController {

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    private static final String CAPTCHA_PREFIX = "mall:captcha:";
    private static final int CAPTCHA_EXPIRE_SECONDS = 120;

    @GetMapping
    public void generateCaptcha(HttpServletResponse response) throws IOException {
        int width = 100;
        int height = 40;
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();

        g.fillRect(0, 0, width, height);
        Random random = new Random();

        for (int i = 0; i < 50; i++) {
            int x = random.nextInt(width);
            int y = random.nextInt(height);
            int r = random.nextInt(255);
            int g1 = random.nextInt(255);
            int b = random.nextInt(255);
            g.setColor(new Color(r, g1, b));
            g.drawOval(x, y, 2, 2);
        }

        String chars = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz";
        StringBuilder captcha = new StringBuilder();
        for (int i = 0; i < 4; i++) {
            String charStr = String.valueOf(chars.charAt(random.nextInt(chars.length())));
            captcha.append(charStr);
            g.setColor(new Color(random.nextInt(150), random.nextInt(150), random.nextInt(150)));
            g.setFont(new Font("Arial", Font.BOLD, 25));
            g.drawString(charStr, 20 + i * 20, 30);
        }

        for (int i = 0; i < 5; i++) {
            int x1 = random.nextInt(width);
            int y1 = random.nextInt(height);
            int x2 = random.nextInt(width);
            int y2 = random.nextInt(height);
            g.setColor(new Color(random.nextInt(200), random.nextInt(200), random.nextInt(200)));
            g.drawLine(x1, y1, x2, y2);
        }

        g.dispose();

        String captchaId = UUID.randomUUID().toString().replace("-", "").substring(0, 16);
        stringRedisTemplate.opsForValue().set(CAPTCHA_PREFIX + captchaId, captcha.toString().toLowerCase(), CAPTCHA_EXPIRE_SECONDS, TimeUnit.SECONDS);

        response.setContentType("image/png");
        response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        response.setHeader("Pragma", "no-cache");
        response.setHeader("Expires", "0");
        response.setHeader("Captcha-Id", captchaId);
        ImageIO.write(image, "png", response.getOutputStream());
    }
}