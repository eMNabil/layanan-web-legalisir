package com.polstat.legalisir.model;

public class Enums {

    public enum Role {
        ADMIN,
        PETUGAS,
        ALUMNI
    }

    public enum JenisDokumen {
        IJAZAH,
        TRANSKRIP
    }

    public enum MetodePengambilan {
        LANGSUNG,
        PERWAKILAN,
        POS
    }

    public enum StatusPermohonan {
        DIAJUKAN,
        DIVERIFIKASI,
        DIPROSES,
        SELESAI,
        DITOLAK
    }
}