-- Skema ini adalah representasi, disarankan menggunakan ddl-auto=update

CREATE TABLE IF NOT EXISTS `users` (
                                       `id` BIGINT NOT NULL AUTO_INCREMENT,
                                       `nama` VARCHAR(255) NOT NULL,
    `email` VARCHAR(255) NOT NULL,
    `password` VARCHAR(255) NOT NULL,
    `role` VARCHAR(50) NOT NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `UK_email` (`email`)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `ijazah` (
                                        `id` BIGINT NOT NULL AUTO_INCREMENT,
                                        `nomor_ijazah` VARCHAR(255) NOT NULL,
    `nama_mahasiswa` VARCHAR(255) NOT NULL,
    `tahun_lulus` VARCHAR(50) NOT NULL,
    `file_path` VARCHAR(255) DEFAULT NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `UK_nomor_ijazah` (`nomor_ijazah`)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `transkrip` (
                                           `id` BIGINT NOT NULL AUTO_INCREMENT,
                                           `nomor_transkrip` VARCHAR(255) NOT NULL,
    `nama_mahasiswa` VARCHAR(255) NOT NULL,
    `tahun_lulus` VARCHAR(50) NOT NULL,
    `file_path` VARCHAR(255) DEFAULT NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `UK_nomor_transkrip` (`nomor_transkrip`)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `permohonan_legalisir` (
                                                      `id` BIGINT NOT NULL AUTO_INCREMENT,
                                                      `user_id` BIGINT NOT NULL,
                                                      `tanggal_pengajuan` DATETIME NOT NULL,
                                                      `jenis_dokumen` VARCHAR(50) NOT NULL,
    `metode_pengambilan` VARCHAR(50) NOT NULL,
    `status` VARCHAR(50) NOT NULL,
    `surat_kuasa_path` VARCHAR(255) DEFAULT NULL,
    `alamat_pengiriman` VARCHAR(500) DEFAULT NULL,
    `nomor_resi` VARCHAR(100) DEFAULT NULL,
    PRIMARY KEY (`id`),
    KEY `FK_user_legalisir` (`user_id`),
    CONSTRAINT `FK_user_legalisir` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `permohonan_pengambilan_asli` (
                                                             `id` BIGINT NOT NULL AUTO_INCREMENT,
                                                             `user_id` BIGINT NOT NULL,
                                                             `tanggal_pengajuan` DATETIME NOT NULL,
                                                             `jenis_dokumen` VARCHAR(50) NOT NULL,
    `metode_pengambilan` VARCHAR(50) NOT NULL,
    `status` VARCHAR(50) NOT NULL,
    `surat_kuasa_path` VARCHAR(255) DEFAULT NULL,
    `alamat_pengiriman` VARCHAR(500) DEFAULT NULL,
    `nomor_resi` VARCHAR(100) DEFAULT NULL,
    PRIMARY KEY (`id`),
    KEY `FK_user_pengambilan` (`user_id`),
    CONSTRAINT `FK_user_pengambilan` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `laporan_legalisir` (
                                                   `id` BIGINT NOT NULL AUTO_INCREMENT,
                                                   `periode` VARCHAR(100) NOT NULL,
    `jumlah_permohonan` INT NOT NULL DEFAULT 0,
    `jumlah_selesai` INT NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;