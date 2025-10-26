package com.polstat.legalisir.service;

import com.polstat.legalisir.dto.CreatePermohonanLegalisirDto;
import com.polstat.legalisir.dto.LegalisirSelesaiDto;
import com.polstat.legalisir.dto.PermohonanLegalisirDto;
import com.polstat.legalisir.model.User;

import java.util.List;

public interface LegalisirService {
    PermohonanLegalisirDto createPermohonan(User user, CreatePermohonanLegalisirDto createDto);
    List<PermohonanLegalisirDto> getPermohonanByUserId(Long userId);
    List<PermohonanLegalisirDto> getAllPermohonan();
    PermohonanLegalisirDto verifikasiPermohonan(Long permohonanId);
    PermohonanLegalisirDto prosesPermohonan(Long permohonanId);
    PermohonanLegalisirDto selesaikanPermohonan(Long permohonanId, LegalisirSelesaiDto selesaiDto);
}