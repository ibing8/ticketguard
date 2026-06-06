# 🎟️ TicketGuard
**Real-Time Flash-Sale & Fraud Detection Engine**

TicketGuard adalah arsitektur *microservices* berbasis *Event-Driven* yang dirancang untuk menangani konkurensi ekstrem pada saat *Flash-Sale* tiket konser. Sistem ini tidak hanya mengelola jutaan permintaan pembelian secara *real-time*, tetapi juga mendeteksi dan memblokir aktivitas *bot* penipuan tanpa mengorbankan performa.

## 🚀 Teknologi yang Digunakan

* **Bahasa & Framework:** Java 22, Spring Boot 3.5.14, Spring Cloud Gateway 2024.0.0
* **Build Tool:** Gradle (Multi-Module Architecture)
* **Penyimpanan Data Terdistribusi (Polyglot Persistence):**
    * **Redis** (Lettuce + Lua Scripts) - Manajemen antrean memori & *Distributed Lock*.
    * **MongoDB** - Penyimpanan dokumen pesanan yang fleksibel dan cepat.
    * **PostgreSQL** - Penyimpanan relasional ACID untuk analitik finansial.
    * **Elasticsearch** - Mesin pencarian *Full-Text* untuk log audit keamanan.
* **Message Broker:** Apache Kafka & Zookeeper (Pemrosesan Asinkron & *Event-Driven*).
* **Infrastruktur:** Docker & Docker Compose.

---

## 🏗️ Arsitektur Microservices

Sistem ini dipecah menjadi 6 modul independen dengan tanggung jawab spesifik:

1.  **`api-gateway`** (Port 8080)
    Berjalan di atas Spring WebFlux (Asinkron). Menangani perutean (*routing*), CORS, dan pencatatan *log* global untuk semua *traffic* masuk.
2.  **`inventory-service`** (Port 8081)
    Menggunakan **Redis Lua Script** untuk menerapkan *Spin Lock* dan memastikan tidak ada *double-booking* saat ribuan orang mengklik kursi yang sama pada milidetik yang sama.
3.  **`order-service`** (Port 8082)
    Menerima pesanan, menyimpannya sementara ke MongoDB dengan status `PENDING`, lalu menerbitkan `OrderRequestedEvent` ke Kafka dengan menjamin reliabilitas data (*Idempotent Producer* & *Batching*).
4.  **`fraud-service`** (Port 8083)
    Bertindak sebagai Consumer Kafka. Menarik *batch* pesanan dan menggunakan **Java Stream API** untuk mendeteksi anomali secara *real-time* (misal: memblokir 1 IP yang melakukan ratusan *request* per detik).
5.  **`audit-service`** (Port 8084)
    Menyimpan jejak aktivitas penolakan *bot* ke dalam Elasticsearch, memungkinkan tim keamanan melakukan pencarian *full-text* secara instan.
6.  **`analytics-service`** (Port 8085)
    Menarik pesanan yang valid dan menyimpannya ke PostgreSQL. Menyediakan dasbor langsung menggunakan **Advanced Native SQL** (*Common Table Expressions* & *Window Functions*).

---

## 🛠️ Cara Menjalankan Aplikasi

Aplikasi ini sepenuhnya dikemas dalam kontainer (*containerized*). Anda tidak perlu menginstal Kafka, Redis, atau *Database* secara manual di komputer Anda.

### Prasyarat
* [Docker Desktop](https://www.docker.com/products/docker-desktop) (atau Docker Engine + Docker Compose) sudah terinstal dan berjalan.

### Langkah Instalasi

1.  **Kloning Repositori**
    ```bash
    git clone [https://github.com/username-anda/ticketguard.git](https://github.com/username-anda/ticketguard.git)
    cd ticketguard
    ```

2.  **Jalankan dengan Docker Compose**
    Perintah ini akan mengunduh semua *image database*, mengompilasi kode Java 22 terbaru Anda, dan menyalakan seluruh *microservices*.
    ```bash
    docker-compose up --build -d
    ```

3.  **Verifikasi Layanan**
    Gunakan perintah berikut untuk melihat apakah semua layanan berjalan normal (status `Up`):
    ```bash
    docker-compose ps
    ```
    Atau pantau *log* secara langsung:
    ```bash
    docker-compose logs -f api-gateway
    ```

4.  **Matikan Layanan**
    ```bash
    docker-compose down
    ```

---

## 📡 Endpoint Utama (API Reference)

Semua permintaan harus melalui API Gateway (`http://localhost:8080`).

### 1. Pemanasan Cache (Admin)
Memasukkan kuota tiket awal dari *database* ke Redis sebelum *flash-sale* dimulai.
* **POST** `/api/v1/admin/inventory/warmup/{ticketId}?stock=100`

### 2. Pembelian Tiket (User)
Endpoint utama untuk *Flash-Sale*. Mengamankan tiket di Redis lalu memproses pesanan secara asinkron.
* **POST** `/api/v1/inventory/reserve`
* **Body (JSON):**
    ```json
    {
      "userId": "USR-991",
      "ticketId": "VIP-A1",
      "userAgent": "Mozilla/5.0",
      "clickRatePerSecond": 2
    }
    ```

### 3. Pembuatan Pesanan
Mencatat pesanan ke MongoDB dan melempar antrean ke Kafka.
* **POST** `/api/v1/orders/create`
* **Body (JSON):**
    ```json
    {
      "userId": "USR-991",
      "ticketId": "VIP-A1",
      "amount": 1500000.00
    }
    ```

### 4. Laporan Analitik (Dasbor)
Menampilkan 5 pembeli terbanyak per wilayah menggunakan *Advanced SQL*.
* **GET** `/api/v1/analytics/dashboard/top-buyers/{concertId}`

---

## 🧠 Konsep Utama yang Didemonstrasikan

* **Data Grid & Caching Strategy:** Menghindari hancurnya *database* RDBMS saat *traffic* melonjak dengan memindahkan pengecekan ke memori (Redis).
* **Distributed Lock (Concurrency):** Memastikan eksekusi operasi secara atomik di lingkungan multi-server untuk mencegah *race conditions*.
* **Event-Driven Architecture:** Mengurai (*decoupling*) dependensi antar servis. Order Service tidak perlu menunggu Fraud Service selesai berpikir.
* **Functional Programming:** Penggunaan *Java Stream* dan fitur *Pattern Matching* / *Records* modern untuk memproses jutaan data secara bersih (*clean code*).