# 블랙프라이데이

여러 브랜드가 입점한 패션 마켓플레이스에서, 무진장 오픈 순간에도 수량·금액·상태가 어긋나지 않게 주문을 받는 시스템입니다.

## 준비물

- [Docker Desktop](https://www.docker.com/products/docker-desktop/) (켜 둔 상태)

JDK와 Node는 Docker 안에서 빌드하므로 따로 설치하지 않아도 됩니다.

## 실행

```bash
docker compose up -d --build --wait
```

브라우저에서 http://localhost 를 열고 **서버 시각**이 보이면 성공입니다. 처음 빌드할 때는 몇 분 걸립니다.

## 종료

```bash
docker compose down      # 컨테이너만 내린다
docker compose down -v   # DB 데이터까지 지운다
```

## 테스트

Docker가 켜져 있어야 합니다. 테스트가 MySQL, Redis를 컨테이너로 띄웁니다.

```bash
cd backend
./gradlew test
```

## 문제 해결

- **80 포트를 이미 쓰고 있다는 오류**: 다른 웹 서버를 끄거나, `compose.yaml`의 `"80:80"`을 `"8000:80"`처럼 바꾸고 http://localhost:8000 으로 엽니다.

## 문서

- [PRD](docs/PRD.md)
- [ADR](docs/adr/)
- [용어집](GLOSSARY.md)
- [개발 컨벤션](docs/conventions.md)
