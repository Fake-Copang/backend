
package com.example.fake_coupang.wallet;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/wallet")
public class WalletController {

    private final WalletService walletService;

    public WalletController(WalletService walletService) {
        this.walletService = walletService;
    }

    // 지갑 조회
    @GetMapping
    public ResponseEntity<WalletResponse> getWallet(
            @AuthenticationPrincipal Long userId
    ) {
        return ResponseEntity.ok(
                walletService.getWallet(userId)
        );
    }

    // 출석체크
    @PostMapping("/check-in")
    public ResponseEntity<WalletResponse> checkIn(
            @AuthenticationPrincipal Long userId
    ) {
        return ResponseEntity.ok(
                walletService.checkIn(userId)
        );
    }

    // 개발자 전용 충전
    @PostMapping("/dev-charge")
    public ResponseEntity<WalletResponse> devCharge(
            @AuthenticationPrincipal Long userId,
            @RequestBody DevChargeRequest request
    ) {
        return ResponseEntity.ok(
                walletService.devCharge(
                        userId,
                        request
                )
        );
    }
}
