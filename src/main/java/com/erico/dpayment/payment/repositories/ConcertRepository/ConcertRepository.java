package com.erico.dpayment.payment.repositories.ConcertRepository;

import com.erico.dpayment.payment.models.Concert;

import java.util.List;
import java.util.UUID;

public interface ConcertRepository {

    List<Concert> findAll();

    Concert findById(UUID id);

    Concert findByIdForUpdate(UUID id);

    Concert addConcert(Concert concert);

    Concert updateConcert(Concert concert);

    void deleteConcert(UUID id);

    /**
     * Mengurangi kuota secara atomik hanya jika kuota masih mencukupi.
     *
     * @return jumlah baris yang berubah (1 bila berhasil, 0 bila kuota kurang)
     */
    int decrementAvailableQuota(UUID concertId, int quantity);

}
