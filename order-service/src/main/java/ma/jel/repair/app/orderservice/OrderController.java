package ma.jel.repair.app.orderservice;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.UUID;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private static final Logger log = LoggerFactory.getLogger(OrderController.class);
    private final KafkaTemplate<String, RepairRequestedEvent> kafkaTemplate;

    public OrderController(KafkaTemplate<String, RepairRequestedEvent> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    @PostMapping
    public RepairRequestedEvent createRepairOrder(@RequestBody CreateOrderRequest req) {
        var event = new RepairRequestedEvent(
                UUID.randomUUID().toString(),
                req.productSku(),
                req.issueDescription(),
                Instant.now()
        );
        log.info("Publishing repair event orderId={} sku={}", event.orderId(), event.productSku());
        kafkaTemplate.send("repair.requested", event.orderId(), event);
        return event;
    }

    public record CreateOrderRequest(String productSku, String issueDescription) {}
    public record RepairRequestedEvent(String orderId, String productSku, String issueDescription, Instant createdAt) {}
}
