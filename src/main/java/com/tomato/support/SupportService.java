package com.tomato.support;

import com.tomato.order.Order;
import com.tomato.order.OrderRepository;
import com.tomato.user.User;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class SupportService {

    private final ChatClient chatClient;
    private final OrderRepository orderRepository;

    public SupportService(ChatClient.Builder chatClientBuilder, OrderRepository orderRepository) {
        this.chatClient = chatClientBuilder.build();
        this.orderRepository = orderRepository;
    }

    public String chat(User user, SupportRequest request) {
        String orderContext = buildOrderContext(request);

        String systemPrompt = """
                You are a helpful customer support agent for Tomato, a food delivery platform.
                Be concise, friendly and accurate. Only answer questions related to orders and delivery.
                If you don't know something, say so honestly.
                """ + orderContext;

        return chatClient.prompt()
                .system(systemPrompt)
                .user(request.question())
                .call()
                .content();
    }

    private String buildOrderContext(SupportRequest request) {
        if (request.orderId() == null) return "";

        Optional<Order> order = orderRepository.findById(request.orderId());
        if (order.isEmpty()) return "\nNo order found with the provided ID.";

        Order o = order.get();
        return String.format("""
                \nOrder context:
                - Order ID: %s
                - Status: %s
                - Total: $%.2f
                - Placed at: %s
                - Rider assigned: %s
                """,
                o.getId(),
                o.getStatus(),
                o.getTotal(),
                o.getCreatedAt(),
                o.getRider() != null ? "Yes" : "No"
        );
    }
}
