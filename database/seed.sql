--Isi Data Tabel (Seed) untuk Demo Aplikasi ArenaKampus sebanyak 10 baris per tabel (kecuali Users 2 baris, Anggota Tim 10 baris)

-- 1. Seed Users (2 role berbeda untuk demo RBAC)
INSERT INTO users (username, password, nama_lengkap, role) VALUES
('admin',    'admin123',    'Dr. Hendra Wijaya (Koordinator Kemahasiswaan)', 'ADMIN'),
('operator', 'operator123', 'Nadia Putri (Staf Himpunan Mahasiswa)',         'OPERATOR');

-- 2. Seed Data Master 1: Kategori Lomba (10 baris)
INSERT INTO kategori_lomba (kode_kategori, nama_kategori, tingkat_kesulitan, maks_anggota, keterangan) VALUES
('KAT-CP',   'Competitive Programming',      'LANJUT',   3, 'Pemecahan masalah algoritma dan struktur data berbatas waktu'),
('KAT-AI',   'Artificial Intelligence & ML', 'LANJUT',   3, 'Pengembangan model kecerdasan buatan dan analisis data'),
('KAT-UIUX', 'UI/UX Design',                 'MENENGAH', 3, 'Perancangan antarmuka dan pengalaman pengguna aplikasi'),
('KAT-WEB',  'Web & Mobile Development',     'MENENGAH', 3, 'Pengembangan aplikasi web atau mobile siap pakai'),
('KAT-CYB',  'Cyber Security (CTF)',         'LANJUT',   3, 'Capture The Flag, keamanan jaringan, dan kriptografi'),
('KAT-IOT',  'Internet of Things (IoT)',     'LANJUT',   4, 'Prototipe perangkat keras terhubung sensor dan cloud'),
('KAT-BIZ',  'IT Business Plan',             'PEMULA',   3, 'Perancangan model bisnis startup berbasis teknologi'),
('KAT-DATA', 'Data Science & Analytics',     'MENENGAH', 3, 'Eksplorasi dataset, pemodelan statistik, dan visualisasi'),
('KAT-GAME', 'Game Development',             'MENENGAH', 4, 'Pembuatan gim interaktif edukasi maupun hiburan'),
('KAT-KTI',  'Karya Tulis Ilmiah (KTI)',     'PEMULA',   3, 'Penulisan gagasan inovatif dan riset ilmiah mahasiswa');

-- 3. Seed Data Master 2: Kompetisi (10 baris)
INSERT INTO kompetisi (id_kategori, nama_kompetisi, penyelenggara, tingkat, biaya_daftar, tanggal_tutup, kuota_tim, status) VALUES
(1,  'GEMASTIK XIX - Pemrograman',          'Puspresnas Kemendikbudristek', 'NASIONAL',      150000, '2026-12-20', 5, 'BUKA'),
(2,  'Huawei ICT Competition - AI Track',   'Huawei Indonesia',             'INTERNASIONAL', 250000, '2026-12-28', 4, 'BUKA'),
(3,  'COMPFEST UI - UX Design',             'Fasilkom Universitas Indonesia','NASIONAL',     175000, '2026-12-18', 6, 'BUKA'),
(4,  'Arkavidia ITB - Software Engineering','HMIF ITB',                     'NASIONAL',      200000, '2027-01-10', 3, 'BUKA'),
(5,  'Find IT! UGM - Capture The Flag',     'KMTETI UGM',                   'NASIONAL',      150000, '2027-01-15', 2, 'BUKA'),
(6,  'Technocorner - IoT Innovation',       'DTETI UGM',                    'NASIONAL',      225000, '2027-01-20', 4, 'BUKA'),
(7,  'Sumatra Tech Startup Challenge',      'Konsorsium Kampus Sumatra',    'REGIONAL',      100000, '2026-12-15', 8, 'BUKA'),
(8,  'Satria Data - Big Data Challenge',    'BPTI Kemendikbudristek',       'NASIONAL',      120000, '2026-12-22', 5, 'BUKA'),
(9,  'Fasilkom Game Jam 2026',              'BEM Fasilkom-TI',              'KAMPUS',         50000, '2026-12-10', 10,'BUKA'),
(10, 'Pekan Ilmiah Mahasiswa Regional',     'LLDIKTI Wilayah I',            'REGIONAL',       75000, '2026-12-12', 1, 'BUKA');

-- 4. Seed Data Master 3: Mahasiswa (12 baris)
INSERT INTO mahasiswa (nim, nama_lengkap, prodi, angkatan, no_hp, status_aktif) VALUES
('251401001', 'Raka Pratama',          'Ilmu Komputer',      2025, '081260010001', TRUE),
('251401002', 'Siti Aisyah Nasution',  'Ilmu Komputer',      2025, '081260010002', TRUE),
('251401003', 'Budi Santoso',          'Ilmu Komputer',      2025, '081260010003', TRUE),
('251401004', 'Dina Kartika Siregar',  'Teknologi Informasi',2025, '081260010004', TRUE),
('251401005', 'Farhan Hakim',          'Ilmu Komputer',      2025, '081260010005', TRUE),
('251401006', 'Nabila Zahra',          'Teknologi Informasi',2025, '081260010006', TRUE),
('251401007', 'Kevin Jonathan Purba',  'Ilmu Komputer',      2024, '081260010007', TRUE),
('251401008', 'Lestari Wulandari',     'Teknologi Informasi',2024, '081260010008', TRUE),
('251401009', 'Arief Rahman',          'Ilmu Komputer',      2025, '081260010009', TRUE),
('251401010', 'Putri Maharani',        'Teknologi Informasi',2025, '081260010010', TRUE),
('251401011', 'Bagas Adi Nugroho',     'Ilmu Komputer',      2024, '081260010011', TRUE),
('251401012', 'Clara Stephanie',       'Teknologi Informasi',2025, '081260010012', TRUE);

-- 5. Seed Data Master 4: Dosen Pembimbing (10 baris)
INSERT INTO dosen_pembimbing (nidn, nama_dosen, bidang_keahlian, kuota_bimbingan) VALUES
('0012048801', 'Dr. Rahmat Hidayat, M.Kom',      'Artificial Intelligence & Data Science', 4),
('0015079002', 'Dewi Sartika, S.Kom., M.T.',     'Rekayasa Perangkat Lunak & UI/UX',     5),
('0021098503', 'Prof. Dr. Ir. Andi Lubis',       'Algoritma & Competitive Programming',  3),
('0008039204', 'Fajar Nugraha, M.Sc.',           'Cyber Security & Jaringan',            4),
('0019118905', 'Maya Sari, M.Kom.',              'Sistem Informasi & Bisnis Digital',    5),
('0025068706', 'Dr. Taufik Siregar, M.T.',       'Internet of Things & Embedded System', 3),
('0010029307', 'Rina Melati, M.Cs.',             'Human-Computer Interaction',           4),
('0017088608', 'Eko Prasetyo, M.Kom.',           'Game Engine & Grafika Komputer',       4),
('0004059109', 'Yuniarti Harahap, M.Si.',        'Statistika & Big Data Analytics',      5),
('0029128410', 'Dr. Irwan Tanjung, M.Kom.',      'Semantic Web & Knowledge Graph',       3);

-- 6. Seed Transaksi Contoh (Header: pendaftaran_tim)
INSERT INTO pendaftaran_tim (kode_registrasi, id_kompetisi, id_dosen, id_user, nama_tim, tanggal_daftar, total_biaya, subsidi_kampus, biaya_mandiri, status) VALUES
('REG-2026-0001', 1, 3, 1, 'AlgoMedan Squad',     '2026-11-18', 150000, 105000,  45000, 'DISETUJUI'),
('REG-2026-0002', 2, 1, 2, 'HarvestGuard AI',     '2026-11-20', 250000, 200000,  50000, 'DISETUJUI'),
('REG-2026-0003', 3, 2, 2, 'PixelCraft UX',       '2026-11-22', 175000, 122500,  52500, 'MENUNGGU'),
('REG-2026-0004', 7, 5, 1, 'Nusantara Founders',  '2026-11-23', 100000,  40000,  60000, 'SELESAI');

-- 7. Seed Transaksi Contoh (Detail: anggota_tim)
INSERT INTO anggota_tim (id_pendaftaran, id_mahasiswa, peran_tim) VALUES
(1, 1, 'KETUA'),
(1, 2, 'ANGGOTA'),
(1, 3, 'ANGGOTA'),
(2, 4, 'KETUA'),
(2, 5, 'ANGGOTA'),
(2, 6, 'ANGGOTA'),
(3, 7, 'KETUA'),
(3, 8, 'ANGGOTA'),
(4, 9, 'KETUA'),
(4, 10, 'ANGGOTA');
