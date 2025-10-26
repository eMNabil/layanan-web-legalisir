package com.polstat.legalisir.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "laporan_legalisir")
public class LaporanLegalisir {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String periode;

    @Column(nullable = false)
    private int jumlahPermohonan;

    @Column(nullable = false)
    private int jumlahSelesai;
}