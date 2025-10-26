package com.polstat.legalisir.service.impl;

import com.polstat.legalisir.dto.TranskripDto;
import com.polstat.legalisir.exception.ResourceNotFoundException;
import com.polstat.legalisir.model.Transkrip;
import com.polstat.legalisir.model.User;
import com.polstat.legalisir.repository.TranskripRepository;
import com.polstat.legalisir.repository.UserRepository;
import com.polstat.legalisir.service.TranskripService;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TranskripServiceImpl implements TranskripService {

    private final TranskripRepository transkripRepository;
    private final UserRepository userRepository;
    private final ModelMapper modelMapper;


    private User findUserById(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));
    }


    private TranskripDto mapToDto(Transkrip transkrip) {
        TranskripDto dto = modelMapper.map(transkrip, TranskripDto.class);
        dto.setUserId(transkrip.getUser().getId());
        dto.setNamaPemilik(transkrip.getUser().getNama());
        return dto;
    }

    @Override
    public List<TranskripDto> getAllTranskrip() {
        return transkripRepository.findAll().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    public TranskripDto getTranskripById(Long id) {
        Transkrip transkrip = transkripRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Transkrip", "id", id));
        return mapToDto(transkrip);
    }

    @Override
    @Transactional
    public TranskripDto createTranskrip(TranskripDto transkripDto) {

        User pemilik = findUserById(transkripDto.getUserId());

        Transkrip transkrip = modelMapper.map(transkripDto, Transkrip.class);
        transkrip.setUser(pemilik);

        Transkrip savedTranskrip = transkripRepository.save(transkrip);
        return mapToDto(savedTranskrip);
    }

    @Override
    @Transactional
    public TranskripDto updateTranskrip(Long id, TranskripDto transkripDto) {
        Transkrip transkrip = transkripRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Transkrip", "id", id));


        User pemilik = findUserById(transkripDto.getUserId());

        transkrip.setNomorTranskrip(transkripDto.getNomorTranskrip());
        transkrip.setNamaMahasiswa(transkripDto.getNamaMahasiswa());
        transkrip.setTahunLulus(transkripDto.getTahunLulus());
        transkrip.setFilePath(transkripDto.getFilePath());
        transkrip.setUser(pemilik);

        Transkrip updatedTranskrip = transkripRepository.save(transkrip);
        return mapToDto(updatedTranskrip);
    }

    @Override
    @Transactional
    public void deleteTranskrip(Long id) {
        Transkrip transkrip = transkripRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Transkrip", "id", id));
        transkripRepository.delete(transkrip);
    }
}