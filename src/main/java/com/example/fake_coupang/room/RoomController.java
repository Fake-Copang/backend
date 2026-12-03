
package com.example.fake_coupang.room;

import com.example.fake_coupang.room.dto.PlacementSaveRequest;
import com.example.fake_coupang.room.dto.PlacementSaveResponse;
import com.example.fake_coupang.room.dto.RoomResponse;

import jakarta.persistence.OptimisticLockException;

import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.dao.PessimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/room")
public class RoomController {

    private final RoomService roomService;

    public RoomController(RoomService roomService) {
        this.roomService = roomService;
    }

    @GetMapping
    public RoomResponse getRoom(
            @AuthenticationPrincipal Long userId
    ) {
        return roomService.getRoom(userId);
    }

    @PutMapping("/placements")
    public PlacementSaveResponse savePlacements(
            @AuthenticationPrincipal Long userId,
            @RequestBody PlacementSaveRequest request
    ) {
        return roomService.save(userId, request);
    }

    @ExceptionHandler(RoomService.RoomApiException.class)
    public ResponseEntity<Map<String, Object>> handleRoomError(
            RoomService.RoomApiException e
    ) {

        Map<String, Object> body =
                new LinkedHashMap<>();

        body.put("message", e.getMessage());
        body.put("code", e.getCode());

        if (e.getItemId() != null) {
            body.put("itemId", e.getItemId());
        }

        return ResponseEntity
                .status(e.getStatus())
                .body(body);
    }

    @ExceptionHandler({
            OptimisticLockingFailureException.class,
            OptimisticLockException.class
    })
    public ResponseEntity<Map<String, Object>> handleVersionConflict(
            Exception e
    ) {

        Map<String, Object> body =
                new LinkedHashMap<>();

        body.put("code", "VERSION_CONFLICT");

        body.put(
                "message",
                "다른 곳에서 배치가 변경되었습니다. 다시 불러와 주세요."
        );

        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(body);
    }

    @ExceptionHandler(PessimisticLockingFailureException.class)
    public ResponseEntity<Map<String, Object>> handleLockConflict(
            PessimisticLockingFailureException e
    ) {

        Map<String, Object> body =
                new LinkedHashMap<>();

        body.put("code", "ROOM_BUSY");

        body.put(
                "message",
                "다른 요청을 처리하고 있습니다. 다시 시도해 주세요."
        );

        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(body);
    }
}
