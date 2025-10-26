package com.polstat.legalisir.service.impl;

import com.polstat.legalisir.dto.IjazahDto;
import com.polstat.legalisir.exception.ResourceNotFoundException;
import com.polstat.legalisir.model.Ijazah;
import com.polstat.legalisir.repository.IjazahRepository;
import com.polstat.legalisir.service.IjazahService;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.polstat.legalisir.model.User;
import com.polstat.legalisir.repository.UserRepository;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class IjazahServiceImpl implements IjazahService {

    private final IjazahRepository ijazahRepository;
    private final UserRepository userRepository;
    private final ModelMapper modelMapper;


    private User findUserById(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));
    }

    private IjazahDto mapToDto(Ijazah ijazah) {
        IjazahDto dto = modelMapper.map(ijazah, IjazahDto.class);
        dto.setUserId(ijazah.getUser().getId());
        dto.setNamaPemilik(ijazah.getUser().getNama());
        return dto;
    }

    @Override
    public List<IjazahDto> getAllIjazah() {
        return ijazahRepository.findAll().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    public IjazahDto getIjazahById(Long id) {
        Ijazah ijazah = ijazahRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Ijazah", "id", id));
        return mapToDto(ijazah);
    }

    @Override
    @Transactional
    public IjazahDto createIjazah(IjazahDto ijazahDto) {
        User pemilik = findUserById(ijazahDto.getUserId());

        Ijazah ijazah = modelMapper.map(ijazahDto, Ijazah.class);
        ijazah.setUser(pemilik);

        Ijazah savedIjazah = ijazahRepository.save(ijazah);
        return mapToDto(savedIjazah);
    }

    @Override
    @Transactional
    public IjazahDto updateIjazah(Long id, IjazahDto ijazahDto) {
        Ijazah ijazah = ijazahRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Ijazah", "id", id));

        User pemilik = findUserById(ijazahDto.getUserId());

        ijazah.setNomorIjazah(ijazahDto.getNomorIjazah());
        ijazah.setNamaMahasiswa(ijazahDto.getNamaMahasiswa());
        ijazah.setTahunLulus(ijazahDto.getTahunLulus());
        ijazah.setFilePath(ijazahDto.getFilePath());
        ijazah.setUser(pemilik);
        Ijazah updatedIjazah = ijazahRepository.save(ijazah);
        return mapToDto(updatedIjazah);
    }

    @Override
    @Transactional
    public void deleteIjazah(Long id) {
        Ijazah ijazah = ijazahRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Ijazah", "id", id));
        ijazahRepository.delete(ijazah);
    }
}