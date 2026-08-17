package com.ecommerce.interceptor;

import com.alibaba.fastjson2.JSON;
import com.ecommerce.context.UserContext;
import com.ecommerce.utils.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.HashMap;
import java.util.Map;

@Component
public class UserAuthInterceptor implements HandlerInterceptor {

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @Value("${jwt.header}")
    private String header;

    @Value("${jwt.prefix}")
    private String prefix;

    @Value("${mall.redis.prefix.user-token}")
    private String userTokenPrefix;

    @Value("${mall.redis.prefix.admin-token}")
    private String adminTokenPrefix;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String token = request.getHeader(header);
        if (token == null || token.isEmpty()) {
            writeUnauthorized(response, "未登录");
            return false;
        }

        if (token.startsWith(prefix + " ")) {
            token = token.substring(prefix.length() + 1);
        }

        if (!jwtUtil.validateToken(token)) {
            writeUnauthorized(response, "token无效或已过期");
            return false;
        }

        String type = jwtUtil.getTypeFromToken(token);
        if (!"user".equals(type) && !"admin".equals(type)) {
            writeUnauthorized(response, "token类型错误");
            return false;
        }

        Long userId = jwtUtil.getUserIdFromToken(token);
        String redisKey = "admin".equals(type) ? adminTokenPrefix + userId : userTokenPrefix + userId;
        String redisToken = stringRedisTemplate.opsForValue().get(redisKey);

        if (redisToken == null || !redisToken.equals(token)) {
            writeUnauthorized(response, "登录已过期，请重新登录");
            return false;
        }

        UserContext.setUserId(userId);
        UserContext.setTokenType(type);
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) throws Exception {
        UserContext.clearAll();
    }

    private void writeUnauthorized(HttpServletResponse response, String message) throws IOException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json;charset=UTF-8");
        Map<String, Object> result = new HashMap<>();
        result.put("code", 401);
        result.put("message", message);
        result.put("data", null);
        PrintWriter writer = response.getWriter();
        writer.write(JSON.toJSONString(result));
        writer.flush();
        writer.close();
    }
}
