package com.erico.dpayment.payment.controllers;

import com.erico.dpayment.payment.dtos.Wallet.CreateWalletRequest;
import com.erico.dpayment.payment.dtos.Wallet.DebitWalletRequest;
import com.erico.dpayment.payment.dtos.Wallet.UpdateWalletBalanceRequest;
import com.erico.dpayment.payment.dtos.Wallet.WalletResponse;
import com.erico.dpayment.payment.mappers.WalletDtoMapper;
import com.erico.dpayment.payment.models.Wallet;
import com.erico.dpayment.payment.services.WalletService.WalletService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/wallets")
@RequiredArgsConstructor
public class WalletController {

    private final WalletService walletService;

    @GetMapping
    public List<WalletResponse> findAll() {
        return walletService.findAll()
                .stream()
                .map(WalletDtoMapper::toResponse)
                .toList();
    }

    @GetMapping("/{id}")
    public WalletResponse findById(@PathVariable UUID id) {
        return WalletDtoMapper.toResponse(walletService.getById(id));
    }

    @GetMapping("/owner/{ownerId}")
    public WalletResponse findByOwner(@PathVariable UUID ownerId) {
        return WalletDtoMapper.toResponse(walletService.getByOwner(ownerId));
    }

    @PostMapping
    public ResponseEntity<WalletResponse> create(@Valid @RequestBody CreateWalletRequest request) {
        Wallet wallet = WalletDtoMapper.toModel(request);
        Wallet created = walletService.addWallet(wallet);

        return ResponseEntity
                .created(URI.create("/api/wallets/" + created.getId()))
                .body(WalletDtoMapper.toResponse(created));
    }

    @PatchMapping("/{id}/balance")
    public WalletResponse updateBalance(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateWalletBalanceRequest request
    ) {
        Wallet updated = walletService.updateBalance(id, request.balance());
        return WalletDtoMapper.toResponse(updated);
    }

    @PostMapping("/{id}/debit")
    public WalletResponse debit(
            @PathVariable UUID id,
            @Valid @RequestBody DebitWalletRequest request
    ) {
        Wallet debited = walletService.debit(id, request.amount());
        return WalletDtoMapper.toResponse(debited);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        walletService.deleteWallet(id);
        return ResponseEntity.noContent().build();
    }

}
