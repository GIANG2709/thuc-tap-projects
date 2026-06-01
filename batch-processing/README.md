# Batch Processing voi Spring Batch, Job Scheduling va S3 File Input

Repository nay dung de nop bai thuc tap ve chu de:

> Batch Processing voi Spring Batch + Job Scheduling + S3 File Input

## Yeu cau de bai

| Yeu cau | Trang thai |
|---|---|
| Doc file CSV/Excel tu S3 | Da ho tro |
| Xu ly batch: import, phan tich, thong ke | Da ho tro |
| Lap lich job voi `@Scheduled` hoac Spring Batch | Da ho tro |
| Ghi ket qua ra DB hoac file | Da ho tro |

## Chuc nang chinh

- Doc file `.csv`, `.xls`, `.xlsx` tu Amazon S3.
- Ho tro demo local bang file mau trong `src/main/resources/sample/students.csv`.
- Chay Spring Batch job de import va xu ly tung record.
- Kiem tra record hop le:
  - `VALID`: tat ca cot deu co du lieu.
  - `INVALID`: co cot bi rong.
- Luu ket qua xu ly vao H2 database.
- Thong ke tong so dong, so dong hop le, so dong khong hop le.
- Export ket qua xu ly ra file CSV.
- Lap lich chay job tu dong bang `@Scheduled`.
- Co dashboard web tai `http://localhost:8080`.

## Cong nghe su dung

- Java 17+
- Spring Boot
- Spring Batch
- Spring Data JPA
- Spring Scheduling
- AWS SDK for S3
- Apache Commons CSV
- Apache POI
- H2 Database
- HTML, CSS, JavaScript

## Cach chay ung dung

Chay bang Maven:

```bash
mvn spring-boot:run
```

Neu dung Maven Daemon:

```powershell
mvnd spring-boot:run
```

Ung dung chay tai:

```http
http://localhost:8080
```

H2 console:

```http
http://localhost:8080/h2-console
```

Thong tin dang nhap H2:

- JDBC URL: `jdbc:h2:mem:batchdb`
- User: `sa`
- Password: de trong

## Demo khong can AWS

Project co san file mau:

```text
src/main/resources/sample/students.csv
```

Tren dashboard, nhap key:

```text
classpath:sample/students.csv
```

Sau do bam **Run Batch**.

API chay batch voi file mau:

```powershell
Invoke-RestMethod -Method Post "http://localhost:8080/api/batch/import-s3-file?key=classpath:sample/students.csv"
```

API chay batch voi file Excel demo:

```powershell
Invoke-RestMethod -Method Post "http://localhost:8080/api/batch/import-s3-file?key=sample:students.xlsx"
```

## Cau hinh S3 that

Ung dung dung AWS SDK credential provider mac dinh. Cau hinh bang environment variables:

```bash
AWS_ACCESS_KEY_ID=your-access-key
AWS_SECRET_ACCESS_KEY=your-secret-key
AWS_REGION=ap-southeast-1
AWS_S3_BUCKET=your-bucket-name
```

Vi du file tren S3 co object key:

```text
input/students.csv
```

Thi tren dashboard nhap:

```text
input/students.csv
```

API doc file tu S3:

```http
GET http://localhost:8080/api/s3/files/read?key=input/students.csv
```

API chay batch tu S3:

```http
POST http://localhost:8080/api/batch/import-s3-file?key=input/students.csv
```

## Cac API chinh

| Method | Endpoint | Mo ta |
|---|---|---|
| `GET` | `/api/s3/files/read?key=...` | Doc va parse file CSV/Excel |
| `POST` | `/api/batch/import-s3-file?key=...` | Chay batch job |
| `GET` | `/api/batch/processed-records?key=...` | Xem ket qua da xu ly |
| `GET` | `/api/batch/statistics?key=...` | Xem thong ke |
| `GET` | `/api/batch/export?key=...` | Export ket qua ra CSV |

## Lap lich job tu dong

Scheduler mac dinh dang tat de tranh tu goi S3 khi chua cau hinh AWS.

Muon bat scheduler:

```bash
BATCH_SCHEDULER_ENABLED=true
BATCH_SCHEDULER_S3_KEY=input/students.csv
BATCH_SCHEDULER_CRON=0 */5 * * * *
```

Cron mac dinh:

```text
0 */5 * * * *
```

Nghia la chay moi 5 phut.

## Ghi chu ve du lieu

- Cot `ROW` tren dashboard la so thu tu dong du lieu, khong tinh header.
- Khi chay lai batch voi cung mot file, du lieu cu cua file do se duoc xoa truoc khi import lai de tranh trung lap.
