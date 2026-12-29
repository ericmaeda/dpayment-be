package com.erico.dpayment.payment.services.ConcertService;

import com.erico.dpayment.payment.enums.ConcertStatus;
import com.erico.dpayment.payment.exceptions.ConcertNotFoundException;
import com.erico.dpayment.payment.exceptions.InsufficientQuotaException;
import com.erico.dpayment.payment.models.Concert;
import com.erico.dpayment.payment.repositories.ConcertRepository.ConcertRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ConcertServiceImpl implements ConcertService {

    private final ConcertRepository concertRepository;

    @Override
    @Transactional(readOnly = true)
    public List<Concert> findAll() {
        return concertRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Concert> findById(UUID id) {
        requireId(id);
        return Optional.ofNullable(concertRepository.findById(id));
    }

    @Override
    @Transactional(readOnly = true)
    public Concert getById(UUID id) {
        requireId(id);
        Concert concert = concertRepository.findById(id);
        if (concert == null) {
            throw new ConcertNotFoundException("Konser dengan id " + id + " tidak ditemukan");
        }
        return concert;
    }

    @Override
    @Transactional(readOnly = true)
    public Concert getByIdForUpdate(UUID id) {
        requireId(id);
        Concert concert = concertRepository.findByIdForUpdate(id);
        if (concert == null) {
            throw new ConcertNotFoundException("Konser dengan id " + id + " tidak ditemukan");
        }
        return concert;
    }

    @Override
    @Transactional
    public Concert addConcert(Concert concert) {
        validateConcertFields(concert);

        if (concert.getAvailableQuota() == null) {
            concert.setAvailableQuota(concert.getTotalQuota());
        }
        validateQuota(concert.getTotalQuota(), concert.getAvailableQuota());
        if (concert.getStatus() == null) {
            concert.setStatus(ConcertStatus.UPCOMING);
        }

        return concertRepository.addConcert(concert);
    }

    @Override
    @Transactional
    public Concert updateConcert(Concert concert) {
        if (concert == null || concert.getId() == null) {
            throw new IllegalArgumentException("Id konser wajib diisi");
        }
        Concert existing = getById(concert.getId());
        validateConcertFields(concert);

        if (concert.getAvailableQuota() == null) {
            concert.setAvailableQuota(existing.getAvailableQuota());
        }
        if (concert.getStatus() == null) {
            concert.setStatus(existing.getStatus());
        }
        validateQuota(concert.getTotalQuota(), concert.getAvailableQuota());

        concertRepository.updateConcert(concert);
        return getById(concert.getId());
    }

    @Override
    @Transactional
    public Concert updateStatus(UUID id, ConcertStatus status) {
        requireId(id);
        if (status == null) {
            throw new IllegalArgumentException("Status konser wajib diisi");
        }

        Concert concert = getById(id);
        concert.setStatus(status);
        concertRepository.updateConcert(concert);
        return getById(id);
    }

    @Override
    @Transactional
    public boolean tryDecrementQuota(UUID concertId, int quantity) {
        requireId(concertId);
        validateQuantity(quantity);

        int updated = concertRepository.decrementAvailableQuota(concertId, quantity);
        if (updated > 0) {
            return true;
        }

        // Bedakan antara konser tidak ada dan kuota kurang.
        if (concertRepository.findById(concertId) == null) {
            throw new ConcertNotFoundException("Konser dengan id " + concertId + " tidak ditemukan");
        }
        return false;
    }

    @Override
    @Transactional
    public Concert decrementQuota(UUID concertId, int quantity) {
        requireId(concertId);
        validateQuantity(quantity);

        int updated = concertRepository.decrementAvailableQuota(concertId, quantity);
        if (updated == 0) {
            Concert concert = getById(concertId);
            throw new InsufficientQuotaException(
                    "Kuota tidak cukup. Kuota tersisa: " + concert.getAvailableQuota()
                            + ", diperlukan: " + quantity
            );
        }
        return getById(concertId);
    }

    @Override
    @Transactional
    public void deleteConcert(UUID id) {
        requireId(id);
        getById(id);

        try {
            concertRepository.deleteConcert(id);
        } catch (DataIntegrityViolationException e) {
            throw new IllegalStateException(
                    "Konser tidak dapat dihapus karena masih memiliki order",
                    e
            );
        }
    }

    private void validateConcertFields(Concert concert) {
        if (concert == null) {
            throw new IllegalArgumentException("Konser wajib diisi");
        }
        if (concert.getConcertName() == null || concert.getConcertName().isBlank()) {
            throw new IllegalArgumentException("Nama konser wajib diisi");
        }
        if (concert.getConcertName().trim().length() > 150) {
            throw new IllegalArgumentException("Nama konser maksimal 150 karakter");
        }
        if (concert.getConcertVenue() == null || concert.getConcertVenue().isBlank()) {
            throw new IllegalArgumentException("Lokasi konser wajib diisi");
        }
        if (concert.getConcertVenue().trim().length() > 255) {
            throw new IllegalArgumentException("Lokasi konser maksimal 255 karakter");
        }
        if (concert.getConcertDate() == null) {
            throw new IllegalArgumentException("Tanggal konser wajib diisi");
        }
        if (concert.getTicketPrice() == null || concert.getTicketPrice() <= 0) {
            throw new IllegalArgumentException("Harga tiket harus lebih dari 0");
        }
        if (concert.getTotalQuota() == null || concert.getTotalQuota() < 0) {
            throw new IllegalArgumentException("Total kuota tidak boleh negatif");
        }
    }

    private void validateQuota(int totalQuota, int availableQuota) {
        if (availableQuota < 0) {
            throw new IllegalArgumentException("Kuota tersedia tidak boleh negatif");
        }
        if (availableQuota > totalQuota) {
            throw new IllegalArgumentException("Kuota tersedia tidak boleh melebihi total kuota");
        }
    }

    private void validateQuantity(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Jumlah tiket harus lebih dari 0");
        }
    }

    private void requireId(UUID id) {
        if (id == null) {
            throw new IllegalArgumentException("Id konser wajib diisi");
        }
    }

}
