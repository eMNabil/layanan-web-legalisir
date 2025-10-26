package com.polstat.legalisir.service;

import com.polstat.legalisir.dto.CreatePermohonanPengambilanDto;
import com.polstat.legalisir.dto.PengambilanSelesaiDto;
import com.polstat.legalisir.dto.PermohonanPengambilanDto;
import com.polstat.legalisir.model.User;

import java.util.List;

public interface PengambilanService {
    PermohonanPengambilanDto createPermohonanPengambilan(User user, CreatePermohonanPengambilanDto createDto);
    List<PermohonanPengambilanDto> getPermohonanPengambilanByUserId(Long userId);
    List<PermohonanPengambilanDto> getAllPermohonanPengambilan();
    PermohonanPengambilanDto verifikasiPermohonanPengambilan(Long permohonanId);
    PermohonanPengambilanDto selesaikanPermohonanPengambilan(Long permohonanId, PengambilanSelesaiDto selesaiDto);
}