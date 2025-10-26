package com.polstat.legalisir.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "permohonan_pengambilan_asli")
public class PermohonanPengambilanIjazah {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false)
    private LocalDateTime tanggalPengajuan;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Enums.JenisDokumen jenisDokumen;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Enums.MetodePengambilan metodePengambilan;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Enums.StatusPermohonan status;

    private String suratKuasaPath;
    private String alamatPengiriman;
    private String nomorResi;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ijazah_id", nullable = true)
    private Ijazah ijazah;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "transkrip_id", nullable = true)
    private Transkrip transkrip;
    @PrePersist
    protected void onCreate() {
        tanggalPengajuan = LocalDateTime.now();
        status = Enums.StatusPermohonan.DIAJUKAN;
    }
}