# 🛒 Fake Copang (페이크 쿠팡) - Backend

> 가상의 잔액으로 상품을 주문하고, 구매한 가구와 소품을 3D 가상 공간에 배치해 보며 소비 습관을 점검하는 **페이크 쿠팡**의 백엔드 서버입니다.

- **Frontend Repository**: [Fake-Copang/frontend](https://github.com/Fake-Copang/frontend)
- **API Documentation**: [Postman API 명세서 바로가기](https://documenter.getpostman.com/view/50158959/2sBYHNWi4o)

---

## 🛠 기술 스택 (Tech Stack)
- **Language & Framework**: Java 17, Spring Boot 3.x, Spring Data JPA
- **Database**: PostgreSQL (Supabase)
- **External API**: DummyJSON (초기 상품 데이터 연동)
- **Tools**: Gradle, Postman, GitHub Actions

---

## 🗄 데이터베이스 설계 (ERD)
Supabase PostgreSQL 기반으로 상품, 가상 주문, 3D 방 배치 및 동시성 제어(`version`)를 위한 스키마를 설계했습니다.

<img alt="supabase-schema-xjpaggjkpfzrzsfkuicc" src="https://github.com/user-attachments/assets/4df119a2-ff53-4240-bc39-4896e81d2f8f" />

### 주요 엔티티 구성
- **`user` / `room`**: 사용자 정보 및 개인 3D 방 공간 메타데이터
- **`product` / `placement_property`**: DummyJSON 연동 상품 정보 및 3D 공간 배치 속성(바닥/벽면, 차지 칸 수)
- **`order` / `order_item`**: 가상 주문 내역 및 배송 상태(`주문완료 → 배송중 → 배송완료`) 관리
- **`room_placement`**: 방 내 배치된 아이템 좌표(`x, z, rot`) 및 낙관적 락(`version`) 관리

---

## 📌 주요 API 요약

상세한 요청/응답 스펙과 테스트 예시는 [Postman 명세서](https://documenter.getpostman.com/view/50158959/2sBYHNWi4o)에서 확인할 수 있습니다.

| 도메인 | Method | Endpoint | 설명 |
| :--- | :---: | :--- | :--- |
| **상품** | `GET` | `/api/products` | 카테고리·태그 필터링 및 상품 목록 조회 |
| **주문** | `POST` | `/api/orders` | 가상 잔액 차감 및 상품 주문 생성 |
| **방 배치** | `GET` | `/api/room` | 방 정보, 보유 상품 목록, 현재 배치 상태 조회 |
| **방 배치** | `PUT` | `/api/room/placements` | 방 배치 좌표 일괄 저장 (`400 OVERLAP`, `409 VERSION_CONFLICT` 검증) |

---

## 🚀 로컬 실행 방법 (Getting Started)

### 1. 저장소 클론
```bash
git clone [https://github.com/Fake-Copang/backend.git](https://github.com/Fake-Copang/backend.git)
cd backend
