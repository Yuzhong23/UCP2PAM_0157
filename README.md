# TernakKU — UCP 2 PAM 2026

- **Nama:** Fatur Setia Rahman
- **NIM:** 20230140157
- **Repository:** `UCP2PAM_0157`
- **Branch:**
    - `main` — Aplikasi Mobile Android (Kotlin + Jetpack Compose)
    - `backend` — RESTful API (Node.js + Express + Sequelize + MySQL)

## Deskripsi Proyek

**TernakKU** adalah aplikasi manajemen katalog hewan ternak berbasis Android Kotlin (Jetpack Compose) yang terintegrasi dengan RESTful API Node.js/Express dan database MySQL. Keamanan komunikasi data menggunakan **JSON Web Token (JWT)** dengan *authentication* (Login & Register) serta *authorization* melalui *middleware* `Authorization: Bearer <token>` pada seluruh endpoint CRUDS hewan.

## Arsitektur & Teknologi

- **UI:** 100% Jetpack Compose (Material 3)
- **Arsitektur:** MVVM (`model`, `local`, `apiservice`, `repositori`, `viewmodel`, `view`, `navigasi`)
- **Navigasi:** Navigation Compose (`NavHost`)
- **Networking:** Retrofit 2 + Gson + OkHttp Logging Interceptor
- **Manajemen Sesi:** `SharedPreferences` (`TokenManager`) untuk menyimpan JWT Token
- **Backend & Database:** Node.js, Express, Sequelize ORM, MySQL (XAMPP)

## Fitur Utama

1. **Autentikasi & Otorisasi (JWT):** Register akun baru (validasi username, email, password minimal 8 karakter), Login, penyimpanan token JWT otomatis, Logout, serta redirect otomatis ke Login jika token tidak valid/kadaluarsa (`401`/`403`).
2. **CRUDS Katalog Hewan Ternak:**
    - **Create:** Tambah data hewan (`nama`, `jenis`, `tanggal_lahir`, `harga`, `status`).
    - **Read:** Daftar katalog hewan di halaman utama dan halaman detail hewan.
    - **Update:** Ubah data hewan beserta status ketersediaan (`tersedia` / `terjual`).
    - **Delete:** Hapus data hewan dengan dialog konfirmasi.
    - **Search:** Pencarian *real-time* berdasarkan nama, jenis, atau status hewan.

## Cara Menjalankan (Mac & Windows)

### 1. Jalankan Backend (`branch: backend`)

1. Nyalakan **MySQL** di XAMPP, lalu buat database kosong bernama `ternak` di phpMyAdmin.
2. Clone branch `backend` dan jalankan server:

        git clone -b backend https://github.com/Yuzhong23/UCP2PAM_0157.git ternak-be
        cd ternak-be
        npm install
        npm start

3. Pastikan muncul `Database Syncronized!` dan `Server running on port 3000`.

### 2. Jalankan Aplikasi Android (`branch: main`)

1. Clone branch `main` dan buka di Android Studio:

        git clone -b main https://github.com/Yuzhong23/UCP2PAM_0157.git TernakKU

2. Tunggu Gradle Sync selesai dan jalankan Emulator Android.
3. Aktifkan port forwarding agar emulator terhubung ke backend lokal (`127.0.0.1:3000`):
    - **Windows (Command Prompt / Terminal Android Studio):**

          %LOCALAPPDATA%\Android\Sdk\platform-tools\adb.exe reverse tcp:3000 tcp:3000

    - **macOS:**

          ~/Library/Android/sdk/platform-tools/adb reverse tcp:3000 tcp:3000

4. Klik **Run** di Android Studio.