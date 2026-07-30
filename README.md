# 🎓 BeneFitU (베네핏유)
> **대학생 맞춤 장학금 추천 및 신청 관리 플랫폼**  
> 외부 공공 API 연동을 통해 파편화된 청년 혜택/장학금 데이터를 주기적으로 수집·가공하여 대학생 개개인에게 맞춤형 정보를 제공합니다.
> 
> ![Project Status](https://img.shields.io/badge/Status-Close-brightgreen) ![Java Version](https://img.shields.io/badge/Java-21-orange) ![Spring Boot Version](https://img.shields.io/badge/Spring_Boot-4.1.0-green)

## 1. 팀 구성 및 담당 역할 (Team & Contribution)

* **백엔드 팀:** 총 2명

| 구분 | GitHub ID | 담당 업무 및 기여 내용 |
| :--- | :--- | :--- |
| **백엔드 리더** | `@backstone025` | • **전체 백엔드 아키텍처 및 CI/CD 배포 환경 구축**<br>• 공공 API 데이터 수집 배치 파이프라인(Batch Sub-System) 설계 및 구현<br>• `benefits` 핵심 도메인 DB ERD 설계 및 엔티티 구현<br>• Spring Security & JWT 기반 인증/인가 모듈 구축 |
| **팀원** | `@yeonjip07` | • `users` / `auth` 도메인 기본 CRUD 기능 구현<br>• Swagger API 명세서 작성 |

---

## 2. 개발 환경 및 주요 기술 스택 (Tech Stack)

### 🚀 Environment & Framework
![Java](https://img.shields.io/badge/Java_21-007396?style=for-the-badge&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot_4.1.0-6DB33F?style=for-the-badge&logo=springboot&logoColor=white)
* **Java 21**
  * *이유: LTS(Long-Term Support) 버전의 안정성과 최신 모던 자바 문법 활용*
* **Spring Boot `4.1.0`**
  * **Packaging:** `JAR`
  * **Configuration:** `YAML`

### 📦 Dependencies (Libraries)
![Spring Security](https://img.shields.io/badge/Spring_Security-6DB33F?style=for-the-badge&logo=springsecurity&logoColor=white)
![MySQL](https://img.shields.io/badge/MySQL-4479A1?style=for-the-badge&logo=mysql&logoColor=white)
![Hibernate/JPA](https://img.shields.io/badge/Hibernate_JPA-59666C?style=for-the-badge&logo=hibernate&logoColor=white)
![Swagger](https://img.shields.io/badge/Swagger_OpenAPI-85EA2D?style=for-the-badge&logo=swagger&logoColor=black)
* **Web & Security:** Spring Web, Spring Security, Validation
* **Data & ORM:** Spring Data JPA, MySQL Driver
* **Tooling:** Lombok, Springdoc-openapi (Swagger)

---

## 3. 프로젝트 패키지 구조

```text
com.benefitu.backend
├── global                      # [Global Area] 애플리케이션 공통 Infrastructure 및 모듈
│   ├── config                  # Security, CORS, Swagger 등 시스템 전역 설정
│   │   └── auth                # JWT 인증 필터 및 Security 관련 설정 모듈
│   ├── error                   # Centralized Exception Handling 및 Error Code 관리
│   │   ├── code                # 에러 코드 정의 (HTTP 상태, Custom Code, 에러 메시지)
│   │   ├── exception           # Business/Runtime Custom Exception 클래스
│   │   └── handler             # 전역 예외를 포착하여 공통 API 응답 규격으로 변환
│   └── response                # 공통 API 응답 규격 Wrapper (ApiResponse)
│
└── domain                      # [Domain Area] 비즈니스 도메인별 독립 패키지
    ├── auth                    # 인증 / 인가 (Login/Logout, JWT 발급 및 검증)
    │   ├── controller
    │   ├── dto
    │   ├── errors              # 도메인 전용 커스텀 에러 정의
    │   └── service
    ├── users                   # 사용자 회원 정보 및 마이페이지 도메인
    │   ├── controller
    │   ├── dto
    │   ├── entity
    │   ├── errors
    │   ├── repository
    │   ├── service
    │   └── type                # 도메인 전용 Enum/Type 정의
    └── benefits                # 청년 혜택/정책 정보 핵심 도메인
        ├── controller
        ├── dto
        ├── entity
        ├── errors
        ├── repository
        ├── service
        ├── types
        └── batch               # [Batch Sub-System] 외부 API 데이터 수집 파이프라인
            ├── engine          # 데이터 패치 및 추출(Fetch/Extract) 핵심 엔진
            ├── module          # 외부 Public API 통신 클라이언트 모듈
            ├── scheduler       # 수집 주기 및 스케줄링 관리 (배치 주기 제어)
            └── service         # 엔진과 모듈을 조합해 배치를 총괄 구동하는 서비스
```
© 2026 LikeLion INU. All rights reserved.
