package com.polstat.legalisir.service;

import com.polstat.legalisir.dto.IjazahDto;
import java.util.List;

public interface IjazahService {
    List<IjazahDto> getAllIjazah();
    IjazahDto createIjazah(IjazahDto ijazahDto);
    IjazahDto updateIjazah(Long id, IjazahDto ijazahDto);
    void deleteIjazah(Long id);
    IjazahDto getIjazahById(Long id);
}