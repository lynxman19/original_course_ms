package com.iprody.filter;

import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.Duration;
import java.util.concurrent.ConcurrentHashMap;

@Component
@Order(1)
public class RateLimitFilter implements Filter {

    // Хранит мапу IP-адресов клиентов и их соответствующих бакетов для лимитирования запросов
    private final ConcurrentHashMap<String, Bucket> BUCKETS = new ConcurrentHashMap<>();

    @Override
    public void doFilter(ServletRequest request,
                         ServletResponse response,
                         FilterChain chain)
        throws IOException, ServletException {
        // Получаем IP-адрес клиента для идентификации
        String clientIP = request.getRemoteAddr();

        // Получаем или создаем бакет для этого IP
        Bucket bucket = BUCKETS.computeIfAbsent(clientIP, this::newBucket);

        // Проверяем, есть ли еще токены в бакете для обработки запроса
        if (bucket.tryConsume(1)) {
            chain.doFilter(request, response);
        } else {
            ((HttpServletResponse) response).setStatus(429);
            response.getWriter().write("Too Many Requests");
        }
    }

    private Bucket newBucket(String key) {
        Bandwidth limit = Bandwidth.builder()
            .capacity(2000) // Максимальное число токенов (разрешенных запросов)
            .refillIntervally(10, Duration.ofMinutes(1)) // Пополнение бакета 10-ю токенами каждую 1 минуту
            .build();

        return Bucket.builder()
            .addLimit(limit)
            .build();
    }
}