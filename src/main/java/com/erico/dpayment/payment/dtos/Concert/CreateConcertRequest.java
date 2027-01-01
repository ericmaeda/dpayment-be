package com.erico.dpayment.payment.dtos.Concert;

import com.erico.dpayment.payment.enums.ConcertStatus;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.OffsetDateTime;

public record CreateConcertRequest(
        @NotBlank(message = "Nama konser wajib diisi")
        @Size(max = 150, message = "Nama konser maksimal 150 karakter")
        String concertName,

        String concertDescription,

        @NotBlank(message = "Lokasi konser wajib diisi")
        @Size(max = 255, message = "Lokasi konser maksimal 255 karakter")
        String concertVenue,

        @NotNull(message = "Tanggal konser wajib diisi")
        OffsetDateTime concertDate,

        @NotNull(message = "Harga tiket wajib diisi")
        @Positive(message = "Harga tiket harus lebih dari 0")
        Long ticketPrice,

        @NotNull(message = "Total kuota wajib diisi")
        @Min(value = 0, message = "Total kuota tidak boleh negatif")
        Integer totalQuota,

        @Min(value = 0, message = "Kuota tersedia tidak boleh negatif")
        Integer availableQuota,

        ConcertStatus status
) {
}
