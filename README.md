# MyBand Health (Android)

Aplikasi Android native (Kotlin + Jetpack Compose + Room/SQLite) berdasarkan use case, class diagram,
sequence diagram, dan state machine MyBand Health.

## Cara menjalankan
1. Buka folder ini di **Android Studio** (Koala / 2024.1 atau lebih baru, JDK 17).
2. Tunggu Gradle sync selesai (butuh internet untuk mengunduh dependensi).
3. Jalankan di emulator / HP Android (minimum Android 8.0, API 26).

## Akun demo
| Peran | Email | Password |
|---|---|---|
| Member | member@mybandhealth.com | member123 |
| Personal Trainer | budi.pt@mybandhealth.com | pt12345 |
| Dokter | andi.dokter@mybandhealth.com | dokter123 |

Anda juga bisa mendaftar akun baru (Member / Personal Trainer / Dokter) dari layar login.

## Halaman per peran
- **Member** (tema hijau): Beranda (band, data kesehatan, IllnessAlert), Rencana Workout & Diet (UC-3),
  Konsultasi (UC-2 jadwal PT, UC-4 jadwal Dokter, riwayat + hasil + diagnosis + resep), Profil & Langganan.
- **Personal Trainer** (tema oranye): Jadwal & sesi konsultasi (UC-5), Hasil konsultasi (UC-6), Profil.
- **Dokter** (tema biru): Jadwal & sesi konsultasi (UC-8), Diagnosis (UC-7) & Resep obat (UC-9), Profil.

## Database (Room / SQLite, file `mybandhealth.db`)
`users` (Member/PT/Dokter dibedakan kolom `role`), `band`, `health_data`, `illness_alert`,
`personalized_plan`, `subscription`, `consultations`, `resep`.

## Alur status konsultasi (sesuai state machine)
Dijadwalkan -> Berlangsung -> Completed; Berlangsung <-> Tertunda (koneksi terputus/pulih).

## Catatan
- Database tersimpan lokal di perangkat (belum ada server), jadi Member, PT, dan Dokter harus memakai
  perangkat yang sama untuk demo. Untuk produksi, ganti lapisan Room dengan backend (REST API).
- Band disimulasikan (tombol sinkronisasi menghasilkan data detak jantung & kalori acak).
  Integrasi Bluetooth/BLE ke band asli belum ada.
- Sesi konsultasi berupa pengelolaan status & pencatatan; chat/video real-time belum ada.
- Password di-hash SHA-256 (cukup untuk demo; produksi sebaiknya pakai bcrypt/argon2 di server).
