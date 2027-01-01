package com.erico.dpayment.payment.repositories.OutboxRepository;

import com.erico.dpayment.payment.models.OutboxEvent;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

public interface OutboxRepository {

    OutboxEvent insert(OutboxEvent event);

    /**
     * Mengambil batch event yang siap dikirim dan langsung menandainya PUBLISHING.
     * Baris yang sedang di-claim oleh publisher lain dilewati berkat SKIP LOCKED.
     * next_attempt_at dipakai sebagai lease agar event yang macet bisa di-claim ulang.
     */
    List<OutboxEvent> claimBatch(int limit);

    void markPublished(UUID id);

    void scheduleRetry(UUID id, OffsetDateTime nextAttemptAt, String error);

    void markFailed(UUID id, String error);

}
