# ArenaKampus — Sistem Manajemen Kompetisi & Delegasi Mahasiswa

Aplikasi desktop berbasis **Java 21 (Java Swing + JDBC)** dan **PostgreSQL** untuk mengelola seluruh siklus delegasi kompetisi mahasiswa di tingkat fakultas/universitas: mulai dari pengelolaan data master (Kategori Lomba, Kompetisi, Mahasiswa, Dosen Pembimbing), transaksi pendaftaran tim delegasi beserta validasi aturan bisnis dan perhitungan subsidi otomatis, hingga laporan rekap dan ekspor `.csv`/`.txt`.

> **Repositori GitHub:** `PBOL_Kelompok4_ArenaKampus` (Kelompok 4 — Praktikum PBOL).

---

## Teknologi & Alat yang Digunakan

Sesuai panduan [Praktikum Pemrograman Berorientasi Objek Lanjutan (Guidebook Version)](https://app.notion.com/p/Praktikum-Pemrograman-Beorientasi-Objek-Lanjutan-Guidebook-Version-3c76a188f4b080e7b4edd1bb7d825705):

- **JDK:** Eclipse Temurin OpenJDK 21 LTS (`adoptium.net`)
- **IDE:** IntelliJ IDEA (Proyek Java murni tanpa Maven/Gradle sesuai Bagian 8.1 PDF)
- **Database:** PostgreSQL 18 (atau 14+) & pgAdmin 4
- **Driver JDBC:** `postgresql-42.7.3.jar` di dalam folder `lib/`
- **GUI:** Java Swing (`javax.swing.*`) & AWT (`java.awt.*`)
- **Version Control:** Git & GitHub

---

## Arsitektur Proyek (Berlapis)

Alur data berjalan satu arah dan terpisah rapi: **View (GUI) → Service (Aturan Bisnis) → DAO (SQL/JDBC) → PostgreSQL**.

```text
PBOL_Kelompok4_ArenaKampus/
├── src/
│   └── com/arenakampus/
│       ├── Main.java       # Entry point aplikasi
│       ├── config/         # AppConstants, DatabaseConnection
│       ├── exception/      # ArenaKampusException, ValidasiBisnisException, KuotaPenuhException, AutentikasiException
│       ├── model/          # BaseEntity, Person, User, KategoriLomba, Kompetisi, Mahasiswa, DosenPembimbing, PendaftaranTim, AnggotaTim
│       ├── util/           # FormatUtil, UIStyle, Exportable, ReportExporter
│       ├── dao/            # CrudDao<T> + 6 DAO PostgreSQL
│       ├── service/        # SubsidiPolicy (Polimorfik), AuthService, MasterDataService, PendaftaranService, LaporanService
│       └── view/           # LoginFrame, MainFrame, DashboardPanel, 4 Master Panel, PendaftaranPanel, LaporanPanel
├── database/
│   ├── schema.sql          # 7 tabel, 6 relasi Foreign Key, Check Constraints
│   └── seed.sql            # Data awal (10–12 baris/tabel master + 4 transaksi contoh)
├── lib/
│   └── postgresql-42.7.3.jar  # Driver JDBC PostgreSQL (unduh & taruh di sini)
├── db.properties.example
├── .gitignore
├── README.md
└── PANDUAN_BELAJAR_DAN_PRESENTASI.md
```

---

## Cara Menjalankan di IntelliJ IDEA (Tanpa Maven)

### 1. Siapkan Database PostgreSQL (pgAdmin 4 atau `psql`)
1. Buat database baru bernama `arenakampus_db` di PostgreSQL.
2. Jalankan file `database/schema.sql` pada database `arenakampus_db` untuk membuat 7 tabel dan relasinya.
3. Jalankan file `database/seed.sql` untuk mengisi data contoh (minimal 10 baris per tabel master).

### 2. Konfigurasi Koneksi & Driver JDBC
1. Salin `db.properties.example` menjadi `db.properties` di folder root proyek, lalu sesuaikan `db.url`, `db.user`, dan `db.password` dengan PostgreSQL lokal Anda.
2. Unduh driver JDBC PostgreSQL (`postgresql-42.7.3.jar`) dari `https://jdbc.postgresql.org/download/` lalu letakkan di folder `lib/`.

### 3. Buka & Jalankan di IntelliJ IDEA
1. Buka IntelliJ IDEA → **File → Open** → pilih folder `PBOL_Kelompok4_ArenaKampus`.
2. Pastikan Project SDK mengarah ke **Eclipse Temurin 21** (**File → Project Structure → Project → SDK**).
3. Klik kanan folder `src` → **Mark Directory as → Sources Root**.
4. Klik kanan `lib/postgresql-42.7.3.jar` → **Add as Library...** → **OK**.
5. Buka `src/com/arenakampus/Main.java` lalu klik tombol **Run**.

---

## Akun Demo (Role-Based Access Control)

| Role | Username | Password | Hak Akses |
| :--- | :--- | :--- | :--- |
| **ADMIN** | `admin` | `admin123` | Akses penuh: Dashboard, semua 4 Data Master (Kategori, Kompetisi, Mahasiswa, Dosen), Transaksi + Persetujuan Status (`DISETUJUI`/`DITOLAK`/`SELESAI`), Laporan & Ekspor |
| **OPERATOR** | `operator` | `operator123` | Akses terbatas: Dashboard, Master Kompetisi & Mahasiswa (tombol Hapus nonaktif), Transaksi Pendaftaran Tim, Laporan & Ekspor (Menu Kategori & Dosen terkunci) |

---

## Pemetaan Materi Pertemuan 01–09

| Pertemuan | Materi | Implementasi Nyata di ArenaKampus |
| :---: | :--- | :--- |
| **01** | OOP & Java Basics | Entitas model di `com.arenakampus.model`, package berlapis, anggota `static final` di `AppConstants` & `UIStyle` |
| **02** | Class, Object, Constructor & Access Modifier | Constructor overloading + `this(...)` di `KategoriLomba`/`Mahasiswa`, **copy constructor** di `Mahasiswa(Mahasiswa)` & `Kompetisi(Kompetisi)`, encapsulation `private`/`protected` |
| **03** | Arrays, Strings & List | Array 1D (`AppConstants`, header `JTable`), **Array 2D / Matrix** distribusi Tingkat × Status di `LaporanService`, `StringBuilder` di `FormatUtil` & `ReportExporter`, `ArrayList` di seluruh DAO/Service |
| **04** | Exception & Error Handling | `try-with-resources` di DAO & `ReportExporter`, `multi-catch` di `LaporanService`, `throw`/`throws`, dan 4 custom exception (`ArenaKampusException`, `ValidasiBisnisException`, `KuotaPenuhException`, `AutentikasiException`) |
| **05** | Inheritance, Overriding & Overloading | `BaseEntity` → `Person` → `Mahasiswa` & `DosenPembimbing` (`extends`, `super(...)`, `@Override`), method overloading di `FormatUtil.formatRupiah(...)` dan `PendaftaranService.cariPendaftaran(...)` |
| **06** | Polymorphism, Abstract Class & Interface | Abstract class `BaseEntity` & `Person`; Interface `CrudDao<T>`, `Exportable<T>`, `SubsidiPolicy`; Dynamic binding `SubsidiPolicyFactory` & koleksi polimorfik `List<Person>` di Dashboard |
| **07** | PostgreSQL Database & GUI Swing | JDBC PostgreSQL + transaksi ACID (`commit`/`rollback`) di `PendaftaranTimDao`, CRUD 4 Data Master, 6 FK, Swing + Event Listener |
| **08** | Frame Customization & Layout Managers | Custom ikon `JFrame` (`UIStyle.createAppIcon()`), `UIStyle` (warna, font ≥ 12pt, border), `BorderLayout`, `CardLayout`, `GridBagLayout`, `GridLayout`, `FlowLayout` (tanpa `setLayout(null)`) |
| **09** | Menus, Mouse Events & Project Preparation | `JMenuBar`/`JMenu`/`JMenuItem` di `MainFrame`, `JPopupMenu` klik kanan di semua tabel master & riwayat transaksi, `MouseAdapter` hover sidebar/tombol & double-click detail tim |
