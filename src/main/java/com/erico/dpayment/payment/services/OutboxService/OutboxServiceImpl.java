package com.erico.dpayment.payment.services.OutboxService;

import com.erico.dpayment.payment.models.OutboxEvent;
import com.erico.dpayment.payment.repositories.OutboxRepository.OutboxRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OutboxServiceImpl implements OutboxService {

    private final OutboxRepository outboxRepository;

    @Override
    @Transactional
    public List<OutboxEvent> claimBatch(int limit) {
        return outboxRepository.claimBatch(limit);
    }

    @Override
    @Transactional
    public void markPublished(UUID id) {
        outboxRepository.markPublished(id);
    }

    @Override
    @Transactional
    public boolean markFailedOrRetry(UUID id, int attempts, String error, int maxAttempts) {
        if (attempts >= maxAttempts) {
            outboxRepository.markFailed(id, error);
            return false;
        }

        long delaySeconds = Math.min(30, 1L << Math.min(attempts - 1, 5));
        outboxRepository.scheduleRetry(id, OffsetDateTime.now().plusSeconds(delaySeconds), error);

        return true;
    }

}
