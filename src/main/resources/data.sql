
-- 1. Akun Admin
INSERT INTO users (nama, email, password, role, enabled)
VALUES
    ('Admin Utama', 'admin@polstat.ac.id', '$2a$12$Nc.uGM2TLiC/PcA7./jXMu3t0UO/A1UEv.YnatBrVQn3mHb/spnJi', 'ADMIN', true) -- <-- TAMBAH 'true'
    ON DUPLICATE KEY UPDATE
                         nama = VALUES(nama), password = VALUES(password), role = VALUES(role), enabled = VALUES(enabled);

-- 2. Akun Petugas
INSERT INTO users (nama, email, password, role, enabled)
VALUES
    ('Petugas BAAK', 'petugas@polstat.ac.id', '$2a$12$Nc.uGM2TLiC/PcA7./jXMu3t0UO/A1UEv.YnatBrVQn3mHb/spnJi', 'PETUGAS', true) -- <-- TAMBAH 'true'
    ON DUPLICATE KEY UPDATE
                         nama = VALUES(nama), password = VALUES(password), role = VALUES(role), enabled = VALUES(enabled);

-- 3. Akun Contoh Alumni (Opsional)
INSERT INTO users (nama, email, password, role, enabled)
VALUES
    ('Alumni Keren', 'alumni@test.com', '$2a$12$Nc.uGM2TLiC/PcA7./jXMu3t0UO/A1UEv.YnatBrVQn3mHb/spnJi', 'ALUMNI', true) -- <-- TAMBAH 'true'
    ON DUPLICATE KEY UPDATE
                         nama = VALUES(nama), password = VALUES(password), role = VALUES(role), enabled = VALUES(enabled);