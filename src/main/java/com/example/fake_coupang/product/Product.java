package com.example.fake_coupang.product;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.List;

@Entity
@Table(name = "products")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "product_id")
    private Long id;

    // 외부 API에서 생성한 상품의 ID
    // 개발자가 직접 생성한 상품은 null 허용
    @Column(name = "dummy_id")
    private Long dummyId;

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "price", nullable = false)
    private Integer price;

    @Column(name = "quantity", nullable = false)
    private Integer quantity;

    // 상품의 3D 크기
    @Column(name = "size_x")
    private Integer sizeX;

    @Column(name = "size_y")
    private Integer sizeY;

    @Column(name = "size_z")
    private Integer sizeZ;

    @Column(name = "model_url")
    private String modelUrl;

    @Column(name = "image_url")
    private String imageUrl;

    @Column(name = "category")
    private String category;

    @Enumerated(EnumType.STRING)
    @Column(name = "kind", nullable = false)
    private ProductKind kind = ProductKind.floor;

    @Column(name = "is_surface", nullable = false)
    private Boolean isSurface = false;

    @Column(name = "stackable", nullable = false)
    private Boolean stackable = false;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "tags", columnDefinition = "json")
    private List<String> tags;

    @Builder
    public Product(
            Long dummyId,
            String name,
            Integer price,
            Integer quantity,
            ProductKind kind,
            Boolean isSurface,
            Boolean stackable,
            String modelUrl,
            String imageUrl,
            String category,
            Integer sizeX,
            Integer sizeY,
            Integer sizeZ
    ) {
        this.dummyId = dummyId;
        this.name = name;
        this.price = price;
        this.quantity = quantity;

        this.kind = kind != null
                ? kind
                : ProductKind.floor;

        this.isSurface = isSurface != null
                ? isSurface
                : false;

        this.stackable = stackable != null
                ? stackable
                : false;

        this.modelUrl = modelUrl;
        this.imageUrl = imageUrl;
        this.category = category;
        this.sizeX = sizeX;
        this.sizeY = sizeY;
        this.sizeZ = sizeZ;
    }

    public void updateQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public void updatePrice(Integer price) {
        this.price = price;
    }

    public void updateName(String name) {
        this.name = name;
    }

    public void updateSize(
            Integer sizeX,
            Integer sizeY,
            Integer sizeZ
    ) {
        this.sizeX = sizeX;
        this.sizeY = sizeY;
        this.sizeZ = sizeZ;
    }

    public void updateModelUrl(String modelUrl) {
        this.modelUrl = modelUrl;
    }

    public void updateImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public void updateCategory(String category) {
        this.category = category;
    }

    public void updateTags(List<String> tags) {
        this.tags = tags;
    }

    public void updateKind(ProductKind kind) {
        this.kind = kind;
    }

    public void updateIsSurface(Boolean isSurface) {
        this.isSurface = isSurface;
    }

    public void updateStackable(Boolean stackable) {
        this.stackable = stackable;
    }
}