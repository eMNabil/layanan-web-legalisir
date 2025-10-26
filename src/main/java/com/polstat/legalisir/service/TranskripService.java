package com.polstat.legalisir.service;

import com.polstat.legalisir.dto.TranskripDto;
import java.util.List;

public interface TranskripService {
    List<TranskripDto> getAllTranskrip();
    TranskripDto createTranskrip(TranskripDto transkripDto);
    TranskripDto updateTranskrip(Long id, TranskripDto transkripDto);
    void deleteTranskrip(Long id);
    TranskripDto getTranskripById(Long id);
}