# Healthcare Web

Ung dung Spring Boot quan ly thong tin suc khoe benh nhan.

## Cong nghe

- Java 21
- Spring Boot 3.3.5
- Spring Web
- Spring Data JPA
- Thymeleaf
- H2 Database

## Cach chay

Chay trong thu muc `healthcare-web`:

```powershell
mvn spring-boot:run
```

Neu cong `8080` dang duoc ung dung khac su dung, chay bang cong `8081`:

```powershell
mvn spring-boot:run "-Dspring-boot.run.arguments=--server.port=8081"
```

Sau do mo trinh duyet:

```text
http://localhost:8080
```

Hoac neu chay cong `8081`:

```text
http://localhost:8081
```
