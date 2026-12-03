
package com.example.fake_coupang.wallet;

import com.example.fake_coupang.user.User;
import com.example.fake_coupang.user.UserRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;

@Service
public class WalletService {

    private static final long CHECK_IN_REWARD = 100_000L;

    private static final long MAX_DEV_CHARGE = 1_000_000L;

    private static final ZoneId KST =
            ZoneId.of("Asia/Seoul");

    private final UserRepository userRepository;

    public WalletService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    // 지갑 조회
    @Transactional(readOnly = true)
    public WalletResponse getWallet(Long userId) {

        User user = findUser(userId);

        return toResponse(
                user,
                LocalDate.now(KST)
        );
    }

    // 출석체크 보상 지급
    @Transactional
    public WalletResponse checkIn(Long userId) {

        User user = findUserForUpdate(userId);

        LocalDateTime now = LocalDateTime.now(KST);

        if (user.hasCheckedInToday(now)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "오늘은 이미 출석 보상을 받았습니다."
            );
        }

        try {
            user.claimDailyCheckInReward(
                    now,
                    CHECK_IN_REWARD
            );

        } catch (ArithmeticException e) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "잔액 범위를 초과했습니다."
            );
        }

        return toResponse(
                user,
                now.toLocalDate()
        );
    }

    // 개발자 전용 가상머니 충전
    @Transactional
    public WalletResponse devCharge(
            Long userId,
            DevChargeRequest request
    ) {

        User user = findUserForUpdate(userId);

        // 개발자 권한 검사
        if (!user.isDeveloper()) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "개발자 계정만 사용할 수 있는 기능입니다."
            );
        }

        if (request == null || request.amount() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "충전 금액을 입력해 주세요."
            );
        }

        long amount;

        // 정수가 아닌 금액 및 범위 초과 차단
        try {
            amount = request.amount().longValueExact();

        } catch (ArithmeticException e) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "올바르지 않은 충전 금액입니다."
            );
        }

        if (amount <= 0 || amount > MAX_DEV_CHARGE) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "충전 금액은 1원 이상 100만원 이하여야 합니다."
            );
        }

        // 충전 처리
        try {
            user.chargeVirtualMoney(amount);

        } catch (ArithmeticException e) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "잔액 범위를 초과했습니다."
            );
        }

        // 충전된 잔액 반환
        return toResponse(
                user,
                LocalDate.now(KST)
        );
    }

    // 일반 사용자 조회
    private User findUser(Long userId) {

        validateUserId(userId);

        return userRepository.findById(userId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "사용자를 찾을 수 없습니다."
                        )
                );
    }

    // 잔액 변경 작업의 동시성 제어
    private User findUserForUpdate(Long userId) {

        validateUserId(userId);

        return userRepository.findByIdForUpdate(userId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "사용자를 찾을 수 없습니다."
                        )
                );
    }

    private void validateUserId(Long userId) {

        if (userId == null || userId <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "잘못된 사용자 ID입니다."
            );
        }
    }

    private WalletResponse toResponse(
            User user,
            LocalDate today
    ) {

        LocalDateTime lastCheckInAt =
                user.getLastCheckInAt();

        boolean checkedInToday =
                lastCheckInAt != null
                        && lastCheckInAt.toLocalDate()
                        .isEqual(today);

        return new WalletResponse(
                user.getVirtualMoney(),
                checkedInToday
        );
    }
}
