package edu.eci.arsw.eda;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

public record TransferenciaEvent(
        String eventType,
        String eventId,
        String transferId,
        String from,
        String to,
        String amount,
        String currency,
        String createdAt
) {
    public static TransferenciaEvent create(int sequence, String from, String to, String amount) {
        return new TransferenciaEvent(
                "TransferenciaCreada",
                UUID.randomUUID().toString(),
                "tr-" + sequence,
                from,
                to,
                amount,
                "COP",
                Instant.now().toString()
        );
    }

    public Map<String, String> toMap() {
        return Map.of(
                "eventType", eventType,
                "eventId", eventId,
                "transferId", transferId,
                "from", from,
                "to", to,
                "amount", amount,
                "currency", currency,
                "createdAt", createdAt
        );
    }
}
