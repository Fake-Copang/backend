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

<img alt="supabase-schema-xjpaggjkpfzrzsfkuicc" src="https://github.com/user-attachments/assets/9212eb24-6e5a-4970-a64d-6caecf8667b5" />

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
```

### 2. 사전 요구 사항

로컬에서 백엔드 서버를 띄우기 전에 아래 환경이 준비되어 있어야 합니다.

- **Java:** JDK 17 또는 21 (`java -version`으로 버전 확인)
- **Gradle:** 프로젝트에 포함된 Gradle Wrapper(`./gradlew`) 사용 권장
- **Database:** PostgreSQL (Supabase 프로젝트 또는 로컬 PostgreSQL 인스턴스)
- **Cache / Session (사용 시):** Redis (로컬 실행 또는 원격 인스턴스)

### 3. 환경 변수 및 설정 파일 구성

민감한 DB 접속 정보나 API 키는 저장소에 커밋하지 않고 환경 변수 또는 로컬 설정 파일로 관리합니다.

1. `src/main/resources/application.yml`(또는 `application.properties`)에서 데이터소스, Redis, 세션/보안 관련 프로퍼티 키를 확인합니다.
2. 로컬 환경 변수를 설정합니다. (예시 — 실제 프로젝트에서 쓰는 변수명으로 맞춰주세요)

```bash
export DB_URL="jdbc:postgresql://<HOST>:5432/postgres?sslmode=require"
export DB_USERNAME="<DB_USERNAME>"
export DB_PASSWORD="<DB_PASSWORD>"
```

> 💡 IntelliJ IDEA를 사용하는 경우 **Run/Debug Configurations → Environment variables** 또는 `EnvFile` 플러그인으로 환경 변수를 주입할 수 있습니다.

### 4. 애플리케이션 빌드 및 실행

#### Gradle로 실행 (터미널)

```bash
# 테스트 포함 빌드
./gradlew build

# 테스트 생략 후 빠르게 실행
./gradlew bootRun
```

- 기본 포트는 `http://localhost:8080`입니다.

#### IntelliJ IDEA로 실행

1. 메인 애플리케이션 클래스(`*Application.java`)를 엽니다.
2. 환경 변수가 설정되었는지 확인합니다.
3. **Run (`▶`)** 버튼을 눌러 서버를 시작합니다.
