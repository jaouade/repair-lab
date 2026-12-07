package ma.jel.repair.app.repairservice;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
public class RepairEventListener {

    private static final Logger log = LoggerFactory.getLogger(RepairEventListener.class);

    @KafkaListener(topics = "repair.requested", groupId = "repair-service-group")
    public void onRepairRequested(RepairRequestedEvent event) {
        // Notice: traceId & spanId in Kibana logs automatically match order-service!
        log.info("Received repair request orderId={} sku={} issue={}",
                event.orderId(), event.productSku(), event.issueDescription());
    }

    public record RepairRequestedEvent(String orderId, String productSku, String issueDescription, Instant createdAt) {}
}
