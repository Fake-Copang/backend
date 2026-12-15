package com.example.fake_coupang.product;

import com.example.fake_coupang.placementSpec.PlacementKind;
import com.example.fake_coupang.placementSpec.PlacementSpec;
import com.example.fake_coupang.placementSpec.PlacementSpecRepository;
import com.example.fake_coupang.user.User;
import com.example.fake_coupang.user.UserRepository;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@RestController
@RequestMapping("/api/dev/products")
public class DevProductController {

    private final ProductRepository productRepository;
    private final PlacementSpecRepository placementSpecRepository;
    private final UserRepository userRepository;

    public DevProductController(
            ProductRepository productRepository,
            PlacementSpecRepository placementSpecRepository,
            UserRepository userRepository
    ) {
        this.productRepository = productRepository;
        this.placementSpecRepository = placementSpecRepository;
        this.userRepository = userRepository;
    }

    // 상품 추가 요청 DTO
    public record CreateProductRequest(
            String name,
            BigDecimal price,
            BigDecimal quantity,
            String imageUrl,
            String modelUrl,
            String category,
            List<String> tags,
            PlacementRequest placement
    ) {}

    // 상품 배치 속성 요청 DTO
    public record PlacementRequest(
            PlacementKind kind,
            BigDecimal widthCells,
            BigDecimal depthCells,
            BigDecimal heightCells,
            BigDecimal modelHeight,
            String color,
            Boolean surface,
            Boolean stackable
    ) {}

    // 상품 추가 응답 DTO
    public record CreateProductResponse(
            Long id,
            String name,
            Integer price,
            String imageUrl,
            String modelUrl
    ) {}

    // 개발자 전용 상품 추가 API
    @PostMapping
    @Transactional
    public ResponseEntity<CreateProductResponse> createProduct(
            @AuthenticationPrincipal Long userId,
            @RequestBody CreateProductRequest request
    ) {

        // 로그인 여부 확인
        if (userId == null) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "로그인이 필요합니다."
            );
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "사용자 정보가 없습니다."
                ));

        // 개발자 권한 확인
        if (!user.isDeveloper()) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "개발자 계정만 상품을 추가할 수 있습니다."
            );
        }

        // 상품 정보 검증
        if (request == null) {
            throw badRequest("상품 정보가 없습니다.");
        }

        String name = validateName(request.name());

        int price = validateInteger(
                request.price(),
                1,
                Integer.MAX_VALUE,
                "가격"
        );

        int quantity = validateInteger(
                request.quantity(),
                0,
                Integer.MAX_VALUE,
                "재고"
        );

        validateUrl(request.imageUrl(), "상품 이미지");
        validateUrl(request.modelUrl(), "3D 모델");

        if (request.category() != null
                && request.category().length() > 255) {

            throw badRequest("카테고리가 너무 깁니다.");
        }

        if (request.tags() != null) {
            for (String tag : request.tags()) {
                if (tag == null || tag.isBlank()) {
                    throw badRequest("잘못된 태그 정보입니다.");
                }
            }
        }

        // 배치 속성 검증
        PlacementRequest placement = request.placement();

        if (placement == null || placement.kind() == null) {
            throw badRequest("상품 배치 정보가 없습니다.");
        }

        int widthCells = validateInteger(
                placement.widthCells(),
                1,
                8,
                "가로 칸 수"
        );

        Integer depthCells = null;
        Integer heightCells = null;
        BigDecimal modelHeight = null;

        boolean isFloor = placement.kind() == PlacementKind.FLOOR;

        // 바닥 상품
        if (isFloor) {

            depthCells = validateInteger(
                    placement.depthCells(),
                    1,
                    8,
                    "깊이 칸 수"
            );

            modelHeight = validateModelHeight(
                    placement.modelHeight()
            );

            if (placement.heightCells() != null) {
                throw badRequest(
                        "바닥 상품의 heightCells는 null이어야 합니다."
                );
            }

            // 벽 상품
        } else {

            heightCells = validateInteger(
                    placement.heightCells(),
                    1,
                    5,
                    "높이 칸 수"
            );

            if (placement.depthCells() != null
                    || placement.modelHeight() != null) {

                throw badRequest(
                        "벽 상품의 depthCells와 modelHeight는 null이어야 합니다."
                );
            }
        }

        // 색상 검증
        if (placement.color() == null
                || !placement.color().matches("#[0-9a-fA-F]{6}")) {

            throw badRequest("올바르지 않은 색상입니다.");
        }

        if (placement.surface() == null
                || placement.stackable() == null) {

            throw badRequest("상품 배치 속성이 누락되었습니다.");
        }

        if (!isFloor
                && (placement.surface() || placement.stackable())) {

            throw badRequest(
                    "벽 상품에는 적층 속성을 사용할 수 없습니다."
            );
        }

        // Product 엔티티 생성
        Product product = Product.builder()
                .dummyId(null)
                .name(name)
                .price(price)
                .quantity(quantity)
                .imageUrl(request.imageUrl())
                .modelUrl(request.modelUrl())
                .category(request.category())
                .kind(isFloor
                        ? ProductKind.floor
                        : ProductKind.wall)
                .isSurface(placement.surface())
                .stackable(placement.stackable())
                .build();

        // Product Builder에는 tags가 없으므로 별도 설정
        product.updateTags(request.tags());

        // 상품 저장 및 product_id 생성
        Product savedProduct =
                productRepository.saveAndFlush(product);

        // 상품 배치 속성 생성
        PlacementSpec spec = new PlacementSpec();

        spec.setProduct(savedProduct);
        spec.setKind(placement.kind());
        spec.setWidthCells(widthCells);
        spec.setDepthCells(depthCells);
        spec.setHeightCells(heightCells);
        spec.setModelHeight(modelHeight);
        spec.setColor(placement.color());
        spec.setModelUrl(request.modelUrl());
        spec.setSurface(placement.surface());
        spec.setStackable(placement.stackable());

        // 배치 속성 저장
        placementSpecRepository.saveAndFlush(spec);

        // 성공 응답
        CreateProductResponse response =
                new CreateProductResponse(
                        savedProduct.getId(),
                        savedProduct.getName(),
                        savedProduct.getPrice(),
                        savedProduct.getImageUrl(),
                        savedProduct.getModelUrl()
                );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // 상품 이름 검증
    private String validateName(String name) {

        if (name == null
                || name.isBlank()
                || name.trim().length() > 100) {

            throw badRequest(
                    "상품 이름은 1자 이상 100자 이하여야 합니다."
            );
        }

        return name.trim();
    }

    // 정수 및 범위 검증
    private int validateInteger(
            BigDecimal value,
            int min,
            int max,
            String field
    ) {

        if (value == null) {
            throw badRequest(field + " 정보가 없습니다.");
        }

        final int number;

        try {
            number = value.intValueExact();

        } catch (ArithmeticException e) {
            throw badRequest(field + "은 정수여야 합니다.");
        }

        if (number < min || number > max) {
            throw badRequest(
                    field + "의 허용 범위는 "
                            + min + " ~ " + max + "입니다."
            );
        }

        return number;
    }

    // 모델 높이 검증
    private BigDecimal validateModelHeight(BigDecimal height) {

        if (height == null
                || height.signum() <= 0
                || height.compareTo(new BigDecimal("99.99")) > 0) {

            throw badRequest("잘못된 모델 높이입니다.");
        }

        try {
            return height.setScale(
                    2,
                    RoundingMode.UNNECESSARY
            );

        } catch (ArithmeticException e) {
            throw badRequest(
                    "모델 높이는 소수점 둘째 자리까지 입력할 수 있습니다."
            );
        }
    }

    // 파일 주소 검증
    private void validateUrl(String url, String field) {

        if (url == null
                || url.isBlank()
                || url.length() > 255
                || !url.startsWith("/")
                || url.startsWith("//")
                || url.contains("..")
                || url.contains("\\")) {

            throw badRequest(field + " 주소가 올바르지 않습니다.");
        }
    }

    private ResponseStatusException badRequest(String message) {

        return new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                message
        );
    }
}