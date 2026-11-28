-- 7 Tabel (1 Users, 4 Data Master, 2 Transaksi Header-Detail)

-- Hapus tabel lama jika ada
DROP TABLE IF EXISTS anggota_tim CASCADE;
DROP TABLE IF EXISTS pendaftaran_tim CASCADE;
DROP TABLE IF EXISTS kompetisi CASCADE;
DROP TABLE IF EXISTS dosen_pembimbing CASCADE;
DROP TABLE IF EXISTS mahasiswa CASCADE;
DROP TABLE IF EXISTS kategori_lomba CASCADE;
DROP TABLE IF EXISTS users CASCADE;

-- 1. Users 
CREATE TABLE users (
    id_user       SERIAL PRIMARY KEY,
    username      VARCHAR(50)  NOT NULL UNIQUE,
    password      VARCHAR(100) NOT NULL,
    nama_lengkap  VARCHAR(100) NOT NULL,
    role          VARCHAR(20)  NOT NULL CHECK (role IN ('ADMIN', 'OPERATOR')),
    created_at    TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Data Master
-- 2. Kategori Lomba
CREATE TABLE kategori_lomba (
    id_kategori       SERIAL PRIMARY KEY,
    kode_kategori     VARCHAR(20)  NOT NULL UNIQUE,
    nama_kategori     VARCHAR(100) NOT NULL,
    tingkat_kesulitan VARCHAR(20)  NOT NULL CHECK (tingkat_kesulitan IN ('PEMULA', 'MENENGAH', 'LANJUT')),
    maks_anggota      INT          NOT NULL CHECK (maks_anggota >= 1 AND maks_anggota <= 10),
    keterangan        TEXT
);

-- 3. Kompetisi (FK -> kategori_lomba)
CREATE TABLE kompetisi (
    id_kompetisi    SERIAL PRIMARY KEY,
    id_kategori     INT            NOT NULL REFERENCES kategori_lomba(id_kategori) ON UPDATE CASCADE ON DELETE RESTRICT,
    nama_kompetisi  VARCHAR(150)   NOT NULL,
    penyelenggara   VARCHAR(120)   NOT NULL,
    tingkat         VARCHAR(20)    NOT NULL CHECK (tingkat IN ('KAMPUS', 'REGIONAL', 'NASIONAL', 'INTERNASIONAL')),
    biaya_daftar    NUMERIC(12, 2) NOT NULL CHECK (biaya_daftar >= 0),
    tanggal_tutup   DATE           NOT NULL,
    kuota_tim       INT            NOT NULL CHECK (kuota_tim >= 0),
    status          VARCHAR(20)    NOT NULL DEFAULT 'BUKA' CHECK (status IN ('BUKA', 'TUTUP'))
);

-- 4. Mahasiswa
CREATE TABLE mahasiswa (
    id_mahasiswa  SERIAL PRIMARY KEY,
    nim           VARCHAR(20)  NOT NULL UNIQUE,
    nama_lengkap  VARCHAR(100) NOT NULL,
    prodi         VARCHAR(80)  NOT NULL,
    angkatan      INT          NOT NULL CHECK (angkatan >= 2018 AND angkatan <= 2030),
    no_hp         VARCHAR(25)  NOT NULL,
    status_aktif  BOOLEAN      NOT NULL DEFAULT TRUE
);

-- 5. Dosen Pembimbing
CREATE TABLE dosen_pembimbing (
    id_dosen         SERIAL PRIMARY KEY,
    nidn             VARCHAR(20)  NOT NULL UNIQUE,
    nama_dosen       VARCHAR(100) NOT NULL,
    bidang_keahlian  VARCHAR(100) NOT NULL,
    kuota_bimbingan  INT          NOT NULL CHECK (kuota_bimbingan >= 1 AND kuota_bimbingan <= 20)
);


-- Transaksi
-- 6. Pendaftaran Tim Delegasi
--    Relasi FK -> kompetisi, dosen_pembimbing, users
CREATE TABLE pendaftaran_tim (
    id_pendaftaran   SERIAL PRIMARY KEY,
    kode_registrasi  VARCHAR(30)    NOT NULL UNIQUE,
    id_kompetisi     INT            NOT NULL REFERENCES kompetisi(id_kompetisi) ON UPDATE CASCADE ON DELETE RESTRICT,
    id_dosen         INT            NOT NULL REFERENCES dosen_pembimbing(id_dosen) ON UPDATE CASCADE ON DELETE RESTRICT,
    id_user          INT            NOT NULL REFERENCES users(id_user) ON UPDATE CASCADE ON DELETE RESTRICT,
    nama_tim         VARCHAR(100)   NOT NULL,
    tanggal_daftar   DATE           NOT NULL DEFAULT CURRENT_DATE,
    total_biaya      NUMERIC(12, 2) NOT NULL CHECK (total_biaya >= 0),
    subsidi_kampus   NUMERIC(12, 2) NOT NULL CHECK (subsidi_kampus >= 0),
    biaya_mandiri    NUMERIC(12, 2) NOT NULL CHECK (biaya_mandiri >= 0),
    status           VARCHAR(20)    NOT NULL DEFAULT 'MENUNGGU'
                     CHECK (status IN ('MENUNGGU', 'DISETUJUI', 'DITOLAK', 'SELESAI'))
);

-- 7. Anggota Tim Delegasi
--    Relasi FK -> pendaftaran_tim, mahasiswa
CREATE TABLE anggota_tim (
    id_anggota      SERIAL PRIMARY KEY,
    id_pendaftaran  INT         NOT NULL REFERENCES pendaftaran_tim(id_pendaftaran) ON UPDATE CASCADE ON DELETE CASCADE,
    id_mahasiswa    INT         NOT NULL REFERENCES mahasiswa(id_mahasiswa) ON UPDATE CASCADE ON DELETE RESTRICT,
    peran_tim       VARCHAR(20) NOT NULL CHECK (peran_tim IN ('KETUA', 'ANGGOTA')),
    UNIQUE (id_pendaftaran, id_mahasiswa)
);

-- Indeks tambahan untuk mempercepat pencarian dan laporan
CREATE INDEX idx_kompetisi_kategori    ON kompetisi(id_kategori);
CREATE INDEX idx_pendaftaran_kompetisi ON pendaftaran_tim(id_kompetisi);
CREATE INDEX idx_pendaftaran_status    ON pendaftaran_tim(status);
CREATE INDEX idx_anggota_pendaftaran   ON anggota_tim(id_pendaftaran);
