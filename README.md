# FinFlow — Finansal İşlem ve Para Transferi Sistemi

FinFlow, müşteri ve hesap yönetimi, finansal işlemler,
işlem geçmişi ve finansal raporlama özellikleri sunan
REST API tabanlı bir backend uygulamasıdır.

## Teknolojiler

- Java 21
- Spring Boot 4.1.3
- Spring Data JPA / Hibernate
- PostgreSQL 17
- Flyway
- Maven
- Docker & Docker Compose
- Swagger / OpenAPI
- JUnit, Mockito ve Testcontainers

## Özellikler

- Müşteri oluşturma, güncelleme ve listeleme
- Bir müşteriye ait birden fazla hesap oluşturma
- Hesap detayları ve bakiye sorgulama
- Aktif/pasif hesap yönetimi
- Para yatırma, para çekme ve hesaplar arası transfer
- Benzersiz finansal işlem referans numarası
- PENDING, SUCCESS ve FAILED işlem durumları
- Başarısız işlem nedenlerinin kaydedilmesi
- Filtrelenebilir ve sayfalanabilir işlem geçmişi
- Günlük, haftalık ve aylık finansal raporlar
- Hesap bazlı finansal raporlar
- Başarılı ve başarısız işlem istatistikleri

## Kurulum ve Çalıştırma

### Gereksinimler

- Git
- Docker
- Docker Compose

### 1. Projeyi klonlayın

```bash
git clone https://github.com/sudemasali/finflow.git
cd finflow
```

### 2. Ortam değişkenlerini hazırlayın

Windows PowerShell:

```powershell
Copy-Item .env.example .env
```

Linux / macOS:

```bash
cp .env.example .env
```

.env dosyasındaki veritabanı bilgilerini düzenleyin.

Örnek geliştirme ortamı yapılandırması:

```env
DB_NAME=finflow
DB_USERNAME=finflow_user
DB_PASSWORD=change_me
```

### 3. Uygulamayı başlatın

```bash
docker compose up -d --build
```

Veritabanı şeması Flyway migration dosyaları
aracılığıyla otomatik olarak oluşturulur.

### 4. API dokümantasyonu

- Swagger UI:
  http://localhost:8080/swagger-ui/index.html
- OpenAPI JSON:
  http://localhost:8080/v3/api-docs
- Health endpoint:
  http://localhost:8080/api/health

### Uygulamayı durdurma

```bash
docker compose stop
```

Veritabanı kayıtları Docker volume içerisinde korunur.

## API Endpoint'leri

### Customer

| Method | Endpoint | Açıklama |
|---|---|---|
| POST | /api/customers | Müşteri oluşturma |
| GET | /api/customers | Müşterileri listeleme |
| PUT | /api/customers/{id} | Müşteri güncelleme |

### Account

| Method | Endpoint | Açıklama |
|---|---|---|
| POST | /api/accounts | Hesap oluşturma |
| GET | /api/accounts | Hesapları listeleme |
| GET | /api/accounts/{id} | Hesap detayları |
| GET | /api/accounts/customer/{customerId} | Müşteri hesapları |
| PATCH | /api/accounts/{id}/status | Hesap durumu güncelleme |

### Transaction

| Method | Endpoint | Açıklama |
|---|---|---|
| POST | /api/transactions/deposit | Para yatırma |
| POST | /api/transactions/withdraw | Para çekme |
| POST | /api/transactions/transfer | Para transferi |
| GET | /api/transactions/{transactionNumber} | İşlem detayları |
| GET | /api/accounts/{accountId}/transactions | İşlem geçmişi |

### Report

| Method | Endpoint | Açıklama |
|---|---|---|
| GET | /api/reports/summary | Genel finansal özet |
| GET | /api/reports/period | Dönemsel raporlama |
| GET | /api/reports/accounts/{accountId} | Hesap bazlı rapor |

## Örnek API Kullanımı

### Müşteri oluşturma

POST /api/customers

```json
{
  "firstName": "Ahmet",
  "lastName": "Demir",
  "email": "ahmet@example.com"
}
```

### Hesap oluşturma

POST /api/accounts

```json
{
  "customerId": 1
}
```

### Para yatırma

POST /api/transactions/deposit

```json
{
  "accountId": 1,
  "amount": 1000.00
}
```

### Para transferi

POST /api/transactions/transfer

```json
{
  "sourceAccountId": 1,
  "targetAccountId": 2,
  "amount": 250.00
}
```

Örnek ID değerleri yerine sistemde oluşturulan
gerçek kayıt ID'leri kullanılmalıdır.

### İşlem geçmişini filtreleme

GET /api/accounts/1/transactions?type=TRANSFER&status=SUCCESS&page=0&size=10&sortBy=createdAt&sortDirection=DESC

### Günlük rapor

GET /api/reports/period?period=DAILY&date=2026-12-08

## Yazılım Mimarisi

Projede katmanlı mimariye sahip modüler monolit
yaklaşımı benimsenmiştir.

```text
Client / Swagger
       |
   Controller
       |
     Service
       |
   Repository
       |
  PostgreSQL
```

### Modüller

- customer: Müşteri yönetimi
- account: Hesap ve bakiye yönetimi
- transaction: Finansal işlemler ve işlem geçmişi
- report: Finansal raporlama
- exception: Merkezi hata yönetimi

Controller katmanı HTTP isteklerini karşılar.
Service katmanı iş akışlarını ve iş kurallarını yönetir.
Repository katmanı veritabanı erişimini sağlar.
Entity sınıfları veritabanı modelini temsil eder.
DTO sınıfları API veri giriş ve çıkışlarını düzenler.

## Veritabanı Modeli

- Customer ve Account arasında bire-çok ilişki bulunur.
- Transaction, kaynak ve hedef hesaplarla ilişkilidir.
- Her finansal işlem benzersiz bir UUID referansına sahiptir.

## Teknik Tasarım Kararları

### Finansal Hassasiyet

Parasal hesaplamalarda BigDecimal, veritabanında
NUMERIC(19,2) kullanılmıştır.

Negatif bakiye, geçersiz tutar ve maksimum bakiye
aşımı kontrolleri uygulanmıştır.

### Transaction Yönetimi ve Atomicity

Finansal işlemler @Transactional kapsamında
gerçekleştirilir.

Para transferinde kaynak ve hedef hesap bakiyelerinin
güncellenmesi ile işlem kaydının oluşturulması aynı
veritabanı transaction'ı içerisinde gerçekleştirilir.

Beklenmeyen sistem hatalarında değişiklikler
rollback ile geri alınır.

### Concurrency Control

Eş zamanlı bakiye güncellemelerinde oluşabilecek
race condition problemlerini önlemek amacıyla
PESSIMISTIC_WRITE kilitleme mekanizması kullanılmıştır.

Transfer işlemlerinde hesaplar ID sırasına göre
kilitlenerek deadlock riski azaltılmıştır.

### İşlem Geçmişinin Korunması

Finansal işlem kayıtlarının DELETE ve TRUNCATE
komutlarıyla silinmesini engelleyen PostgreSQL
trigger mekanizması kullanılmıştır.

Beklenen iş kuralı ihlallerinde başarısız işlemler
FAILED durumuyla kayıt altına alınır.

### Veritabanı Migration Yönetimi

Flyway kullanılarak veritabanı şeması
versiyonlanmıştır.

Hibernate otomatik şema oluşturmak yerine mevcut
şemayı validate modunda kontrol eder.

### API Validasyonu ve Hata Yönetimi

Request DTO'larında Jakarta Bean Validation
kullanılmıştır.

Merkezi exception handling mekanizmasıyla uygun
HTTP durum kodları ve hata mesajları döndürülür.

### Raporlama

COUNT, SUM ve GROUP BY işlemleri veritabanı
seviyesinde gerçekleştirilir.

Projection kullanılarak yalnızca gerekli rapor
verileri alınır.

Gerçek para giriş ve çıkışlarında yalnızca SUCCESS
durumundaki işlemler dikkate alınır.

Dönemsel raporlarda Europe/Istanbul zaman dilimi
kullanılır.

## Testler

JUnit, Mockito ve Testcontainers kullanılarak
26 birim ve entegrasyon testi hazırlanmıştır.

Test edilen temel senaryolar:

- Para yatırma ve çekme
- Yetersiz bakiye
- Geçersiz işlem tutarları
- Pasif hesap işlemleri
- Maksimum bakiye kontrolü
- Para transferi
- İşlem durum geçişleri
- Eş zamanlı para çekme
- Transaction rollback
- Başarısız işlemlerde bakiye tutarlılığı

Testleri çalıştırmak için Java 21 ve çalışan bir
Docker ortamı gereklidir.

Windows:

```powershell
cd backend
.\mvnw.cmd test
```

Linux / macOS:

```bash
cd backend
./mvnw test
```

Entegrasyon testlerinde Testcontainers aracılığıyla
ayrı bir PostgreSQL test ortamı oluşturulur.

## Kapsam ve Geliştirme Alanları

Bu proje teknik değerlendirme kapsamında
geliştirilmiş bir backend uygulamasıdır.

- Frontend geliştirilmemiştir.
- Tek para birimi varsayılmıştır.
- Authentication ve authorization kapsam dışındadır.
- İstek bazlı idempotency mekanizması bulunmamaktadır.
- PENDING durumu mevcut senkron işlem akışında geçicidir.
- Beklenmeyen sistem hatalarının işlem kaydı,
  rollback nedeniyle kalıcı olmayabilir.
- Üretim ortamı için ek güvenlik, izleme ve
  denetim mekanizmaları gereklidir.