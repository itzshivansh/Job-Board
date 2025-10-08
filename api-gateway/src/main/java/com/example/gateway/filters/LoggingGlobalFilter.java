package com.example.gateway.filters;

import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.core.Ordered;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@Component
public class LoggingGlobalFilter implements GlobalFilter, Ordered {

    private final WebClient webClient = WebClient.create("http://localhost:8082"); // Notification Service

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        String path = exchange.getRequest().getURI().getPath();
        HttpMethod method = exchange.getRequest().getMethod();
        String incomingLog = "[Gateway] Incoming request: " + method + " " + path;

        // Send incoming request log
        sendLog(incomingLog);

        return chain.filter(exchange)
                .doOnError(throwable -> {
                    String errorLog = "[Gateway] Error in request: " + method + " " + path + " | " + throwable.getMessage();
                    throwable.printStackTrace();
                    sendLog(errorLog);
                })
                .doOnSuccess(aVoid -> {
                    String completedLog = "[Gateway] Completed request: " + method + " " + path;
                    System.out.println(completedLog);
                    sendLog(completedLog);
                });
    }

    private void sendLog(String log) {
        webClient.post()
                .uri("/logs")
                .header("Content-Type", "text/plain")
                .bodyValue(log)
                .retrieve()
                .bodyToMono(String.class)
                .doOnError(err -> System.out.println("Failed to send log: " + err.getMessage()))
                .subscribe();
    }

    @Override
    public int getOrder() {
        return -1;
    }
}
