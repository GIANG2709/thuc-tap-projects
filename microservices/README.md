# Spring Cloud Microservices

Project minh hoa kien truc microservices gom ba nghiep vu doc lap:

- `user-service`: quan ly nguoi dung.
- `product-service`: quan ly san pham va ton kho.
- `order-service`: quan ly don hang.
- `discovery-server`: dang ky va tim kiem service bang Eureka.
- `config-server`: cung cap cau hinh tap trung.
- `api-gateway`: route request den service thong qua Eureka.

## Kien truc

```text
Client
  |
  v
API Gateway :8080
  |-- /api/users/**    -> user-service :8081
  |-- /api/products/** -> product-service :8082
  `-- /api/orders/**   -> order-service :8083

Config Server :8888 -> config-repository/
Eureka Server :8761 <- tat ca gateway va business service
```

Moi business service dung mot H2 database rieng. Khong service nao truy cap truc
tiep database cua service khac.

## Cau truc thu muc

```text
.
|-- api-gateway/
|-- config-repository/
|-- config-server/
|-- discovery-server/
|-- order-service/
|-- product-service/
|-- user-service/
|-- Dockerfile
|-- docker-compose.yml
`-- pom.xml
```

## Chay bang Docker

```bash
docker compose up --build
```

Sau khi khoi dong:

- Eureka Dashboard: http://localhost:8761
- Config Server: http://localhost:8888/user-service/default
- API Gateway: http://localhost:8080

## Chay bang Maven

Build tat ca module:

```bash
mvn clean package
```

Chay theo thu tu o cac terminal rieng:

```bash
mvn -pl discovery-server spring-boot:run
mvn -pl config-server spring-boot:run
mvn -pl user-service spring-boot:run
mvn -pl product-service spring-boot:run
mvn -pl order-service spring-boot:run
mvn -pl api-gateway spring-boot:run
```

## API mau

Tao nguoi dung:

```bash
curl -X POST http://localhost:8080/api/users \
  -H "Content-Type: application/json" \
  -d '{"name":"Nguyen Van A","email":"a@example.com"}'
```

Tao san pham:

```bash
curl -X POST http://localhost:8080/api/products \
  -H "Content-Type: application/json" \
  -d '{"name":"Laptop","price":15000000,"stock":10}'
```

Tao don hang:

```bash
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -d '{"userId":1,"productId":1,"quantity":2}'
```

`order-service` kiem tra user va product thong qua Eureka/LoadBalancer truoc
khi luu. Gia don hang duoc lay truc tiep tu `product-service`, dong thoi don
hang se bi tu choi neu san pham khong du ton kho.

## Test tu dong

```bash
mvn test
```

Test bao phu CRUD user/product, tinh tong don hang, cap nhat trang thai va
khong ghi don hang khi user khong ton tai hoac ton kho khong du.
