package com.erico.dpayment.payment.services.ConcertService;

import com.erico.dpayment.payment.enums.ConcertStatus;
import com.erico.dpayment.payment.models.Concert;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ConcertService {

    List<Concert> findAll();

    Optional<Concert> findById(UUID id);

    Concert getById(UUID id);

    Concert getByIdForUpdate(UUID id);

    Concert addConcert(Concert concert);

    Concert updateConcert(Concert concert);

    Concert updateStatus(UUID id, ConcertStatus status);

    /**
     * Mengurangi kuota secara atomik. Mengembalikan false bila kuota tidak cukup.
     *
     * @throws com.erico.dpayment.payment.exceptions.ConcertNotFoundException bila konser tidak ditemukan
     */
    boolean tryDecrementQuota(UUID concertId, int quantity);

    /**
     * Mengurangi kuota secara atomik atau melempar InsufficientQuotaException.
     */
    Concert decrementQuota(UUID concertId, int quantity);

    void deleteConcert(UUID id);

}
