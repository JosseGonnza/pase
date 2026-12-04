package io.github.jossegonnza.pase.auth;

import io.github.bucket4j.Bucket;
import io.github.bucket4j.ConsumptionProbe;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class LoginAttempts {

    private final Map<String, Bucket> buckets = new ConcurrentHashMap<>();

    public ConsumptionProbe tryAttempt(String address) {
        return bucketFor(address).tryConsumeAndReturnRemaining(1);
    }

    public void forgive(String address) {
        bucketFor(address).addTokens(1);
    }

    private Bucket bucketFor(String address) {
        return buckets.computeIfAbsent(address, ignored -> Bucket.builder()
                .addLimit(limit -> limit.capacity(5).refillGreedy(5, Duration.ofMinutes(1)))
                .build());
    }
}
