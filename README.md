# PMDS+ 1on1 Service

PMDS+ 평가 시스템을 위한 1on1 서비스 프로젝트입니다.

## 기술 스택

- **Backend**: Java 17, Spring Boot 3.2.0, H2 Database
- **Frontend**: Vue 3, Vite

## 프로젝트 구조

```
oneonone/
├── backend/          # Spring Boot 백엔드
└── frontend/         # Vue3 프론트엔드
```

## 실행 방법

### Backend 실행

Maven Wrapper를 사용하여 실행합니다 (Maven 설치 불필요):

```bash
cd backend
./mvnw spring-boot:run
```

또는 Maven이 설치되어 있다면:

```bash
cd backend
mvn spring-boot:run
```

백엔드는 `http://localhost:8080`에서 실행됩니다.

### Frontend 실행

```bash
cd frontend
npm install
npm run dev
```

프론트엔드는 `http://localhost:5173`에서 실행됩니다.

## 개발 환경

- Java 17 이상
- Node.js 18 이상
- Maven 3.6 이상 (또는 Maven Wrapper 사용)

