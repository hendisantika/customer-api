# customer-api

[![CI/CD](https://github.com/hendisantika/customer-api/actions/workflows/ci.yml/badge.svg)](https://github.com/hendisantika/customer-api/actions/workflows/ci.yml)
[![Docker Pulls](https://img.shields.io/docker/pulls/hendisantika/customer-api?logo=docker&logoColor=white)](https://hub.docker.com/r/hendisantika/customer-api)
[![Docker Image Size](https://img.shields.io/docker/image-size/hendisantika/customer-api/latest?logo=docker&logoColor=white&label=image%20size)](https://hub.docker.com/r/hendisantika/customer-api/tags)
[![Dependabot](https://img.shields.io/badge/dependabot-daily%2005%3A00%20WIB-025E8C?logo=dependabot&logoColor=white)](.github/dependabot.yml)
[![License: MIT](https://img.shields.io/github/license/hendisantika/customer-api)](LICENSE)

![Kotlin](https://img.shields.io/badge/Kotlin-2.5.0-7F52FF?logo=kotlin&logoColor=white)
![Java](https://img.shields.io/badge/Java-25-ED8B00?logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.2.0-6DB33F?logo=springboot&logoColor=white)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-19-4169E1?logo=postgresql&logoColor=white)
![Gradle](https://img.shields.io/badge/Gradle-9.9.4-02303A?logo=gradle&logoColor=white)
[![Swagger UI](https://img.shields.io/badge/docs-Swagger%20UI-85EA2D?logo=swagger&logoColor=black)](#menjalankan)

Customer Registration API dengan **Spring Boot 4 + Kotlin + PostgreSQL**, disiapkan sebagai backend untuk aplikasi
Android **CustomerRegistration** (Kotlin + Jetpack Compose).

Aturan validasi dan pesan error sengaja disamakan dengan form di aplikasi Android, sehingga error dari server bisa
langsung ditampilkan di bawah field yang sesuai.

## Tech Stack

| Komponen        | Versi                                   |
|-----------------|-----------------------------------------|
| Kotlin          | 2.5.0                                   |
| Java            | 25 (Gradle toolchain)                   |
| Spring Boot     | 4.2.0 (Web MVC, Data JPA, Validation)   |
| Database        | PostgreSQL 19 (Alpine 3.24) + Flyway    |
| Dokumentasi API | springdoc-openapi 3 (Swagger UI)        |
| Test            | JUnit 5, MockMvc, Testcontainers        |
| Build           | Gradle 9.9.4 (Kotlin DSL)               |

## Menjalankan

### 1. Jalankan PostgreSQL

```bash
docker compose up -d postgres
# jika port 5432 sudah dipakai PostgreSQL lokal:
DB_PORT=55432 docker compose up -d postgres
```

### 2. Jalankan aplikasi

```bash
./gradlew bootRun
# bila memakai port database lain:
DB_URL=jdbc:postgresql://localhost:55432/customerdb ./gradlew bootRun
```

Atau jalankan aplikasi + database sekaligus di Docker:

```bash
docker compose --profile app up -d --build
```

| URL                                     | Keterangan                                  |
|-----------------------------------------|---------------------------------------------|
| http://localhost:8080/                  | Redirect otomatis ke Swagger UI             |
| http://localhost:8080/swagger-ui        | Swagger UI (dokumentasi API interaktif)     |
| http://localhost:8080/v3/api-docs       | OpenAPI JSON                                |
| http://localhost:8080/actuator/health   | Health check                                |

Dev server: https://customers.jvm.my.id (lihat [Deploy](#deploy-dev-server)).

### Environment variable

| Variable      | Default                                       |
|---------------|-----------------------------------------------|
| `DB_URL`      | `jdbc:postgresql://localhost:5432/customerdb` |
| `DB_USERNAME` | `customer`                                    |
| `DB_PASSWORD` | `customer123`                                 |
| `PORT`        | `8080`                                        |
| `DB_PORT`     | `5432` (port host PostgreSQL di compose)      |

### Test

```bash
./gradlew test   # butuh Docker aktif untuk Testcontainers
```

## Docker Image

Image multi-arch (`linux/amd64`, `linux/arm64`) tersedia di Docker Hub:
[`hendisantika/customer-api`](https://hub.docker.com/r/hendisantika/customer-api).

```bash
docker pull hendisantika/customer-api:latest
docker run -p 8080:8080 \
  -e DB_URL=jdbc:postgresql://host.docker.internal:5432/customerdb \
  -e DB_USERNAME=customer -e DB_PASSWORD=customer123 \
  hendisantika/customer-api:latest
```

| Tag             | Keterangan                                              |
|-----------------|---------------------------------------------------------|
| `latest`        | Build terakhir dari branch `main`                       |
| `<run_number>`  | Nomor run GitHub Actions, misalnya `42` (unik per build) |
| `1.2.3`, `1.2`  | Dari git tag `v1.2.3`                                   |
| `sha-<commit>`  | Commit SHA pendek                                       |

## CI/CD

Workflow [`.github/workflows/ci.yml`](.github/workflows/ci.yml):

| Trigger                             | Build & Test | Push ke Docker Hub | Deploy dev |
|-------------------------------------|:------------:|:------------------:|:----------:|
| Pull request ke `main`              | ✅           | ❌                 | ❌         |
| Push ke `main`                      | ✅           | ✅                 | ✅         |
| Tag `v*`                            | ✅           | ✅                 | ❌         |
| Jadwal harian 05:00 Asia/Jakarta    | ✅           | ✅                 | ❌         |
| Manual (`workflow_dispatch`) di `main` | ✅        | ✅                 | ✅         |

Build ulang harian memastikan patch keamanan base image `eclipse-temurin` ikut masuk ke image.

Secret/variable repository yang dibutuhkan (**Settings → Secrets and variables → Actions**):

| Nama                 | Jenis    | Isi                                                         |
|----------------------|----------|-------------------------------------------------------------|
| `DOCKERHUB_TOKEN`    | Secret   | Docker Hub Personal Access Token (permission Read & Write)  |
| `DOCKERHUB_USERNAME` | Variable | Opsional, default `hendisantika`                            |

Environment **`dev`** (**Settings → Environments → dev**, hanya branch `main`):

| Nama                  | Jenis    | Isi                                                                 |
|-----------------------|----------|---------------------------------------------------------------------|
| `DEV_SSH_KEY`         | Secret   | Private key SSH khusus CI (ed25519)                                 |
| `DEV_SSH_KNOWN_HOSTS` | Secret   | Host key server (`ssh-keyscan`), dipin, tanpa `StrictHostKeyChecking=no` |
| `DEV_SSH_HOST`        | Variable | `deployer@149.41.201.203`                                           |

[Dependabot](.github/dependabot.yml) memeriksa update Gradle, GitHub Actions, Dockerfile, dan `compose.yaml`
setiap hari jam **05:00 Asia/Jakarta**.

## Deploy (Dev Server)

| Item        | Nilai                                                         |
|-------------|---------------------------------------------------------------|
| Server      | `deployer@149.41.201.203` (folder `~/customer-api`)           |
| Domain      | https://customers.jvm.my.id (Cloudflare, zona `jvm.my.id`)    |
| Aplikasi    | container `customer-api`, hanya listen di `127.0.0.1:8081`    |
| Database    | container `customer-api-db` (PostgreSQL 19), tanpa port host; bisa dibuka dari pgAdmin |
| nginx vhost | [`nginx/customers.jvm.my.id.conf`](nginx/customers.jvm.my.id.conf) |

Topologi: `browser → Cloudflare (proxied) → nginx host :80/:443 → customer-api 127.0.0.1:8081 → customer-api-db`

### Deploy / update aplikasi

```bash
./deploy/dev/deploy.sh        # pakai IMAGE_TAG di .env server
./deploy/dev/deploy.sh 15     # deploy image dengan tag nomor run GitHub Actions tertentu
```

Skrip meng-upload [`deploy/dev/compose.yaml`](deploy/dev/compose.yaml), menjalankan `docker compose pull && up -d`,
lalu menunggu `/actuator/health` UP. Pada deploy pertama, `.env` dibuat di server dengan password database acak
(`chmod 600`, tidak pernah masuk git).

### Lihat database di pgAdmin (pgadmin.kinlum.id)

`customer-api-db` ikut join network pgAdmin (`fincore-network`). Database tetap tidak membuka port ke host dan app tetap
hanya di network `backend`. Di pgAdmin: **Register → Server**, lalu isi:

| Tab        | Field                | Nilai                                         |
|------------|----------------------|-----------------------------------------------|
| General    | Name                 | `customer-api (dev)`                          |
| Connection | Host name/address    | `customer-api-db`                             |
| Connection | Port                 | `5432`                                        |
| Connection | Maintenance database | `customerdb`                                  |
| Connection | Username             | `customer`                                    |
| Connection | Password             | nilai `POSTGRES_PASSWORD` di `~/customer-api/.env` |

Ambil password di terminal sendiri (jangan ditempel ke chat/issue):

```bash
ssh deployer@149.41.201.203 'grep ^POSTGRES_PASSWORD= ~/customer-api/.env | cut -d= -f2-'
```

### Auto deploy dari GitHub Actions

Setiap push ke `main`, job `deploy-dev` berjalan setelah image terbit. Job ini men-deploy tag nomor run
(mis. `hendisantika/customer-api:17`), lalu mengecek `https://customers.jvm.my.id/actuator/health`. Riwayatnya terlihat di
tab **Deployments**.

Di server, key CI dikunci di `~/.ssh/authorized_keys` dengan forced command:

```
restrict,command="/home/deployer/customer-api/ci-deploy.sh" ssh-ed25519 AAAA... github-actions@customer-api
```

- Key itu hanya bisa menjalankan [`deploy/dev/ci-deploy.sh`](deploy/dev/ci-deploy.sh). Shell, perintah lain, dan port
  forwarding ditolak.
- Argumen satu-satunya adalah nomor run, dan harus berupa angka.
- Skrip mengganti `IMAGE_TAG` di `.env`, menjalankan `docker compose pull && up -d`, lalu menunggu health UP.
- Kalau health tidak UP, skrip otomatis **rollback** ke tag sebelumnya dan job ditandai gagal.
- Deploy tidak berjalan bersamaan (`flock` di server + `concurrency: deploy-dev`).

Mengganti key CI: buat key baru, ganti baris `github-actions@customer-api` di `authorized_keys`, lalu perbarui secret
`DEV_SSH_KEY`.

### Pasang vhost nginx (sekali, butuh sudo)

```bash
ssh -t deployer@149.41.201.203 'cd ~/customer-api && sudo ./install-nginx.sh'
# atau dengan Cloudflare Origin Certificate *.jvm.my.id (untuk SSL mode Full strict):
ssh -t deployer@149.41.201.203 'cd ~/customer-api && sudo ./install-nginx.sh origin.crt origin.key'
```

[`install-nginx.sh`](deploy/dev/install-nginx.sh) menyalin vhost ke `/etc/nginx/sites-available/`, membuat symlink,
menjalankan `nginx -t`, lalu reload. Jika gagal, semua perubahan dikembalikan. Tanpa cert Cloudflare, skrip membuat
cert self-signed (cukup untuk mode SSL Flexible/Full).

vhost hanya menerima request dari IP Cloudflare (selain itu `444`), memakai IP asli pengunjung dari
`CF-Connecting-IP`, dan membatasi 20 request/detik per IP.

### DNS Cloudflare

Zona `jvm.my.id` → **DNS → Add record**: `A` `customers` → `149.41.201.203`, Proxy status **Proxied** (awan oranye).
Record spesifik ini mengalahkan wildcard `*.jvm.my.id`.

## Endpoint

| Method | Path                                         | Keterangan                                        |
|--------|----------------------------------------------|---------------------------------------------------|
| POST   | `/api/v1/customers`                          | Daftarkan customer baru                           |
| GET    | `/api/v1/customers/availability`             | Cek username/email/NIK/HP masih tersedia          |
| GET    | `/api/v1/customers?page=0&size=20`           | Daftar customer (paging, sort, filter dinamis)    |
| GET    | `/api/v1/customers/{id}`                     | Detail customer                                   |
| PUT    | `/api/v1/customers/{id}`                     | Ubah data customer (tanpa username/password)      |
| DELETE | `/api/v1/customers/{id}`                     | Hapus customer                                    |
| GET    | `/api/v1/regions`                            | Semua provinsi beserta kotanya (untuk dropdown)   |
| GET    | `/api/v1/regions/provinces`                  | Daftar provinsi                                   |
| GET    | `/api/v1/regions/provinces/{id}/cities`      | Daftar kota pada provinsi                         |

### Registrasi customer

`POST /api/v1/customers`

```json
{
  "fullName": "Budi Santoso",
  "nik": "3273010101900001",
  "birthPlace": "Bandung",
  "birthDate": "1990-08-17",
  "gender": "Laki-laki",
  "email": "budi.santoso@email.com",
  "phone": "081234567890",
  "address": "Jl. Merdeka No. 10, RT 02/RW 05",
  "province": "Jawa Barat",
  "city": "Bandung",
  "postalCode": "40111",
  "username": "budi_s",
  "password": "Rahasia123!",
  "confirmPassword": "Rahasia123!",
  "agreeTerms": true,
  "subscribeNewsletter": true
}
```

`gender` menerima `MALE`/`FEMALE` maupun label dari aplikasi (`Laki-laki`/`Perempuan`).

**201 Created** (header `Location` berisi URL customer baru):

```json
{
  "id": "a8f8e476-d76c-4a21-bde1-769d25ee9979",
  "fullName": "Budi Santoso",
  "nik": "3273********0001",
  "birthPlace": "Bandung",
  "birthDate": "1990-08-17",
  "gender": "MALE",
  "genderLabel": "Laki-laki",
  "email": "budi.santoso@email.com",
  "phone": "081234567890",
  "address": "Jl. Merdeka No. 10, RT 02/RW 05",
  "province": "Jawa Barat",
  "city": "Bandung",
  "postalCode": "40111",
  "username": "budi_s",
  "subscribeNewsletter": true,
  "status": "PENDING_VERIFICATION",
  "createdAt": "2026-12-16T00:03:42.012270Z",
  "updatedAt": "2026-12-16T00:03:42.012288Z"
}
```

Password disimpan sebagai hash BCrypt dan tidak pernah dikirim balik. NIK selalu disamarkan di response.

### Aturan validasi

| Field             | Aturan                                                    |
|-------------------|-----------------------------------------------------------|
| `fullName`        | wajib, 3–150 karakter                                     |
| `nik`             | wajib, tepat 16 digit angka, unik                         |
| `birthPlace`      | wajib                                                     |
| `birthDate`       | wajib, format `yyyy-MM-dd`, usia minimal 17 tahun         |
| `gender`          | wajib                                                     |
| `email`           | wajib, format email, unik (tidak peka huruf besar/kecil)  |
| `phone`           | wajib, diawali `08`, 10–13 digit, unik                    |
| `address`         | wajib, maks. 500 karakter                                 |
| `province`/`city` | wajib, kota harus berada di provinsi yang dipilih         |
| `postalCode`      | wajib, 5 digit                                            |
| `username`        | wajib, 4–20 karakter `[a-zA-Z0-9_.]`, unik                |
| `password`        | wajib, minimal 8 karakter, kombinasi huruf dan angka      |
| `confirmPassword` | harus sama dengan `password`                              |
| `agreeTerms`      | harus `true`                                              |

### Format error

Semua error memakai format [RFC 9457 Problem Details](https://www.rfc-editor.org/rfc/rfc9457)
(`application/problem+json`). Error per field ada di properti `errors`, dengan key yang sama dengan nama field request.

**400 Bad Request**, validasi gagal:

```json
{
  "title": "Validasi gagal",
  "status": 400,
  "detail": "Periksa kembali data yang dikirim",
  "errors": {
    "nik": "NIK harus 16 digit angka",
    "birthDate": "Usia minimal 17 tahun",
    "confirmPassword": "Konfirmasi password tidak sama"
  }
}
```

JSON yang tidak bisa dibaca (misalnya tanggal `17-08-1990`) juga dikembalikan dengan `errors` berisi nama field-nya.

**409 Conflict**, data sudah terdaftar:

```json
{
  "title": "Data sudah terdaftar",
  "status": 409,
  "detail": "Beberapa data sudah dipakai customer lain",
  "errors": {
    "email": "Email sudah terdaftar",
    "username": "Username sudah dipakai"
  }
}
```

### Cek ketersediaan

`GET /api/v1/customers/availability?username=budi_s&email=baru@email.com`

```json
{ "username": false, "email": true }
```

`true` berarti masih bisa dipakai. Hanya parameter yang dikirim yang muncul di response. Cocok untuk validasi realtime
saat user selesai mengetik di form.

### Daftar customer (paging, sort & filter dinamis)

`GET /api/v1/customers?page=0&size=20&sort=fullName,asc&province=Jawa Barat&gender=MALE`

| Parameter             | Default          | Keterangan                                                                 |
|-----------------------|------------------|----------------------------------------------------------------------------|
| `page`                | `0`              | Nomor halaman, mulai dari 0                                                |
| `size`                | `20`             | Data per halaman, 1–100                                                    |
| `sort`                | `createdAt,desc` | `field,asc\|desc`, boleh diulang. Field: `fullName`, `email`, `username`, `birthDate`, `gender`, `status`, `city`, `province`, `createdAt`, `updatedAt` |
| `q`                   | –                | Kata kunci pada nama, email, username, atau nomor HP                      |
| `gender`              | –                | `MALE` / `FEMALE`                                                          |
| `status`              | –                | `PENDING_VERIFICATION` / `ACTIVE` / `INACTIVE`                             |
| `province`, `city`    | –                | Nama wilayah (tidak peka huruf besar/kecil)                               |
| `subscribeNewsletter` | –                | `true` / `false`                                                           |

Semua filter opsional dan digabung dengan AND (JPA Specification). Nilai `page`, `size`, atau field `sort` yang tidak
valid menghasilkan `400` dengan detail di `errors`.

```json
{ "content": [ { "username": "budi_s", "...": "..." } ], "page": 0, "size": 20, "totalElements": 1, "totalPages": 1, "last": true }
```

## Integrasi dengan aplikasi Android

Contoh memakai Retrofit + kotlinx.serialization. Nama field request sama persis dengan `CustomerForm` di aplikasi.

```kotlin
interface CustomerApi {
    @POST("api/v1/customers")
    suspend fun register(@Body body: RegisterCustomerRequest): Response<CustomerResponse>

    @GET("api/v1/customers/availability")
    suspend fun availability(
        @Query("username") username: String? = null,
        @Query("email") email: String? = null,
    ): AvailabilityResponse

    @GET("api/v1/regions")
    suspend fun regions(): List<ProvinceWithCities>
}

@Serializable
data class ProblemResponse(val title: String, val status: Int, val errors: Map<String, String> = emptyMap())
```

Tips integrasi:

- **Base URL emulator**: `http://10.0.2.2:8080/` (alias `localhost` milik komputer host). Untuk HTTP non-TLS saat
  development, aktifkan `android:usesCleartextTraffic="true"` atau network security config.
- **Tanggal lahir**: `CustomerForm.birthDateMillis` (UTC) dikonversi ke `LocalDate` lalu dikirim sebagai `yyyy-MM-dd`.
- **Error per field**: untuk status 400/409, parse body menjadi `ProblemResponse`, lalu petakan key `errors` ke enum
  `Field` di aplikasi (`"nik"` → `Field.Nik`, `"email"` → `Field.Email`, dst.) agar pesan muncul di bawah input.
- **Dropdown wilayah**: ganti `CustomerForm.PROVINCES` yang masih hardcode dengan data dari `GET /api/v1/regions`.

## Struktur Proyek

```
src/main/kotlin/id/my/jvm/customerapi
├── CustomerApiApplication.kt
├── common/         # exception, handler error (ProblemDetail), PageResponse
├── config/         # PasswordEncoder, OpenAPI, redirect / ke Swagger UI
├── customer/       # entity, repository, service, controller
│   ├── dto/        # request & response
│   └── validation/ # @MinAge, @StrongPassword, @PasswordMatches
└── region/         # provinsi & kota
src/main/resources
├── application.yml
└── db/migration/   # Flyway: V1 skema, V2 data wilayah
deploy/dev/         # compose.yaml, .env.example, deploy.sh, ci-deploy.sh, install-nginx.sh (dev server)
nginx/              # customers.jvm.my.id.conf (vhost nginx di belakang Cloudflare)
```

### Konvensi migrasi Flyway

Nama file migrasi wajib mengikuti format:

```
V<x>_<DDMMYYYY>_<HHMM>__<description>.sql
```

| Bagian          | Keterangan                                                   |
|-----------------|--------------------------------------------------------------|
| `<x>`           | Nomor urut, mulai dari 1 dan tidak boleh lompat              |
| `<DDMMYYYY>`    | Tanggal file dibuat, misalnya `16122026`                     |
| `<HHMM>`        | Jam file dibuat (24 jam), misalnya `0654`                    |
| `<description>` | Huruf kecil, kata dipisah `_`, misalnya `create_customer_table` |

Contoh: `V3_20122026_1430__add_customer_photo_column.sql`

Format ini dicek otomatis oleh `MigrationNamingTest` saat `./gradlew test`. Jangan mengubah file migrasi yang sudah
pernah dijalankan; buat migrasi baru dengan nomor berikutnya.

## Lisensi

MIT
