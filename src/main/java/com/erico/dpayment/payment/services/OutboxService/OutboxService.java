package com.erico.dpayment.payment.services.OutboxService;

import com.erico.dpayment.payment.models.OutboxEvent;

import java.util.List;
import java.util.UUID;

public interface OutboxService {

    List<OutboxEvent> claimBatch(int limit);

    void markPublished(UUID id);

    boolean markFailedOrRetry(UUID id, int attempts, String error, int maxAttempts);

}
