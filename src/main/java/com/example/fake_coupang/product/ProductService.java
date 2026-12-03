
package com.example.fake_coupang.product;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.server.ResponseStatusException;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ProductService {

    private static final String DUMMY_URL =
            "https://dummyjson.com/products";

    private final ProductRepository productRepository;

    private final RestTemplate restTemplate =
            new RestTemplate();

    public ProductService(
            ProductRepository productRepository
    ) {
        this.productRepository = productRepository;
    }

    @Transactional
    public Product addProduct(
            String name,
            Integer price,
            Integer quantity
    ) {

        String validName = validateName(name);

        validatePrice(price);
        validateQuantity(quantity);

        Map<String, Object> request =
                new HashMap<>();

        request.put("title", validName);
        request.put("price", price);
        request.put("stock", quantity);

        Map<?, ?> response;

        try {

            response = restTemplate.postForObject(
                    DUMMY_URL + "/add",
                    request,
                    Map.class
            );

        } catch (RestClientException e) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "외부 상품 API 요청 실패",
                    e
            );
        }

        if (response == null
                || !(response.get("id") instanceof Number)) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "외부 상품 API 응답 오류"
            );
        }

        Long dummyId =
                ((Number) response.get("id")).longValue();

        Product product = Product.builder()
                .dummyId(dummyId)
                .name(validName)
                .price(price)
                .quantity(quantity)
                .build();

        return productRepository.save(product);
    }

    @Transactional(readOnly = true)
    public List<Product> getAllProducts() {

        return productRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Product getProduct(Long id) {

        return findProduct(id);
    }

    @Transactional
    public Product updateQuantity(
            Long id,
            Integer quantity
    ) {

        validateQuantity(quantity);

        Product product = findProduct(id);

        product.updateQuantity(quantity);

        return product;
    }

    @Transactional
    public Product updateName(
            Long id,
            String name
    ) {

        String validName = validateName(name);

        Product product = findProduct(id);

        product.updateName(validName);

        return product;
    }

    @Transactional
    public Product updatePrice(
            Long id,
            Integer price
    ) {

        validatePrice(price);

        Product product = findProduct(id);

        product.updatePrice(price);

        return product;
    }

    @Transactional(readOnly = true)
    public List<Product> getCheapProducts(int n) {

        validateLimit(n);

        return productRepository
                .findAllByOrderByPriceAsc()
                .stream()
                .limit(n)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<Product> getExpensiveProducts(int n) {

        validateLimit(n);

        return productRepository
                .findAllByOrderByPriceDesc()
                .stream()
                .limit(n)
                .toList();
    }

    @Transactional
    public void deleteProduct(Long id) {

        Product product = findProduct(id);

        try {

            productRepository.delete(product);
            productRepository.flush();

        } catch (DataIntegrityViolationException e) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "다른 데이터에서 참조 중인 상품은 삭제할 수 없습니다.",
                    e
            );
        }
    }

    @Transactional
    public Product updateSize(
            Long id,
            Integer sizeX,
            Integer sizeY,
            Integer sizeZ
    ) {

        if (sizeX == null
                || sizeY == null
                || sizeZ == null
                || sizeX <= 0
                || sizeY <= 0
                || sizeZ <= 0) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "상품 크기는 0보다 커야 합니다."
            );
        }

        Product product = findProduct(id);

        product.updateSize(sizeX, sizeY, sizeZ);

        return product;
    }

    @Transactional
    public Product updateModelUrl(
            Long id,
            String modelUrl
    ) {

        Product product = findProduct(id);

        product.updateModelUrl(modelUrl);

        return product;
    }

    @Transactional
    public Product updateImageUrl(
            Long id,
            String imageUrl
    ) {

        Product product = findProduct(id);

        product.updateImageUrl(imageUrl);

        return product;
    }

    @Transactional
    public Product updateCategory(
            Long id,
            String category
    ) {

        if (category == null || category.isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "상품 카테고리를 입력해 주세요."
            );
        }

        Product product = findProduct(id);

        product.updateCategory(category.trim());

        return product;
    }

    @Transactional
    public Product updateTags(
            Long id,
            List<String> tags
    ) {

        if (tags == null) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "태그 정보가 없습니다."
            );
        }

        for (String tag : tags) {

            if (tag == null || tag.isBlank()) {

                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "잘못된 태그 정보입니다."
                );
            }
        }

        List<String> normalizedTags = tags.stream()
                .map(String::trim)
                .distinct()
                .toList();

        Product product = findProduct(id);

        product.updateTags(normalizedTags);

        return product;
    }

    private Product findProduct(Long id) {

        if (id == null || id <= 0) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "잘못된 상품 ID입니다."
            );
        }

        return productRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "상품을 찾을 수 없습니다."
                ));
    }

    private String validateName(String name) {

        if (name == null
                || name.isBlank()
                || name.trim().length() > 100) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "상품 이름은 1자 이상 100자 이하여야 합니다."
            );
        }

        return name.trim();
    }

    private void validatePrice(Integer price) {

        if (price == null || price < 0) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "상품 가격은 0 이상이어야 합니다."
            );
        }
    }

    private void validateQuantity(Integer quantity) {

        if (quantity == null || quantity < 0) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "상품 수량은 0 이상이어야 합니다."
            );
        }
    }

    private void validateLimit(int n) {

        if (n <= 0) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "조회 개수는 0보다 커야 합니다."
            );
        }
    }
}
