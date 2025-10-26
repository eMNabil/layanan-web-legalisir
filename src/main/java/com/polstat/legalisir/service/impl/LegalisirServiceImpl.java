package com.polstat.legalisir.service.impl;

import com.polstat.legalisir.dto.CreatePermohonanLegalisirDto;
import com.polstat.legalisir.dto.LegalisirSelesaiDto;
import com.polstat.legalisir.dto.PermohonanLegalisirDto;
import com.polstat.legalisir.exception.LegalisirException;
import com.polstat.legalisir.exception.ResourceNotFoundException;
import com.polstat.legalisir.model.*;
import com.polstat.legalisir.repository.PermohonanLegalisirRepository;
import com.polstat.legalisir.repository.UserRepository;
import com.polstat.legalisir.service.LegalisirService;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.polstat.legalisir.repository.IjazahRepository;
import com.polstat.legalisir.repository.TranskripRepository;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class LegalisirServiceImpl implements LegalisirService {

    private final PermohonanLegalisirRepository permohonanRepository;
    private final UserRepository userRepository;
    private final ModelMapper modelMapper;
    private final IjazahRepository ijazahRepository;
    private final TranskripRepository transkripRepository;

    @Override
    @Transactional
    public PermohonanLegalisirDto createPermohonan(User user, CreatePermohonanLegalisirDto createDto) {


        if (createDto.getMetodePengambilan() == Enums.MetodePengambilan.POS &&
                (createDto.getAlamatPengiriman() == null || createDto.getAlamatPengiriman().isEmpty())) {
            throw new LegalisirException(HttpStatus.BAD_REQUEST, "Alamat pengiriman wajib diisi untuk metode POS");
        }


        if (createDto.getMetodePengambilan() == Enums.MetodePengambilan.PERWAKILAN &&
                (createDto.getSuratKuasaPath() == null || createDto.getSuratKuasaPath().isEmpty())) {

            throw new LegalisirException(HttpStatus.BAD_REQUEST, "Surat kuasa wajib diupload untuk metode perwakilan");
        }

        PermohonanLegalisir.PermohonanLegalisirBuilder permohonanBuilder = PermohonanLegalisir.builder()
                .user(user)
                .jenisDokumen(createDto.getJenisDokumen())
                .metodePengambilan(createDto.getMetodePengambilan())
                .alamatPengiriman(createDto.getAlamatPengiriman())
                .suratKuasaPath(createDto.getSuratKuasaPath());


        if (createDto.getJenisDokumen() == Enums.JenisDokumen.IJAZAH) {

            Ijazah ijazah = ijazahRepository.findByUserId(user.getId())
                    .orElseThrow(() -> new LegalisirException(HttpStatus.NOT_FOUND, "Data Ijazah Anda tidak ditemukan. Hubungi Admin."));

            permohonanBuilder.ijazah(ijazah);

        } else if (createDto.getJenisDokumen() == Enums.JenisDokumen.TRANSKRIP) {

            Transkrip transkrip = transkripRepository.findByUserId(user.getId())
                    .orElseThrow(() -> new LegalisirException(HttpStatus.NOT_FOUND, "Data Transkrip Anda tidak ditemukan. Hubungi Admin."));

            permohonanBuilder.transkrip(transkrip);
        }


        PermohonanLegalisir savedPermohonan = permohonanRepository.save(permohonanBuilder.build());
        return mapToDto(savedPermohonan);
    }

    @Override
    public List<PermohonanLegalisirDto> getPermohonanByUserId(Long userId) {

        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException("User", "id", userId);
        }

        List<PermohonanLegalisir> permohonans = permohonanRepository.findByUserId(userId);
        return permohonans.stream().map(this::mapToDto).collect(Collectors.toList());
    }

    @Override
    public List<PermohonanLegalisirDto> getAllPermohonan() {
        return permohonanRepository.findAll().stream().map(this::mapToDto).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public PermohonanLegalisirDto verifikasiPermohonan(Long permohonanId) {
        PermohonanLegalisir permohonan = permohonanRepository.findById(permohonanId)
                .orElseThrow(() -> new ResourceNotFoundException("Permohonan", "id", permohonanId));


        if (permohonan.getStatus() != Enums.StatusPermohonan.DIAJUKAN) {
            throw new LegalisirException(HttpStatus.BAD_REQUEST, "Hanya permohonan dengan status DIAJUKAN yang bisa diverifikasi.");
        }

        permohonan.setStatus(Enums.StatusPermohonan.DIVERIFIKASI);
        PermohonanLegalisir updatedPermohonan = permohonanRepository.save(permohonan);
        return mapToDto(updatedPermohonan);
    }

    @Override
    @Transactional
    public PermohonanLegalisirDto prosesPermohonan(Long permohonanId) {
        PermohonanLegalisir permohonan = permohonanRepository.findById(permohonanId)
                .orElseThrow(() -> new ResourceNotFoundException("Permohonan", "id", permohonanId));


        if (permohonan.getStatus() != Enums.StatusPermohonan.DIVERIFIKASI) {
            throw new LegalisirException(HttpStatus.BAD_REQUEST, "Hanya permohonan yang sudah DIVERIFIKASI yang bisa diproses.");
        }

        permohonan.setStatus(Enums.StatusPermohonan.DIPROSES);
        PermohonanLegalisir updatedPermohonan = permohonanRepository.save(permohonan);
        return mapToDto(updatedPermohonan);
    }


    @Override
    @Transactional
    public PermohonanLegalisirDto selesaikanPermohonan(Long permohonanId, LegalisirSelesaiDto selesaiDto) {
        PermohonanLegalisir permohonan = permohonanRepository.findById(permohonanId)
                .orElseThrow(() -> new ResourceNotFoundException("Permohonan", "id", permohonanId));


        if (permohonan.getStatus() != Enums.StatusPermohonan.DIPROSES && permohonan.getStatus() != Enums.StatusPermohonan.DIVERIFIKASI) {
            throw new LegalisirException(HttpStatus.BAD_REQUEST, "Permohonan belum siap diselesaikan.");
        }


        if (permohonan.getMetodePengambilan() == Enums.MetodePengambilan.POS &&
                (selesaiDto.getNomorResi() == null || selesaiDto.getNomorResi().isEmpty())) {
            throw new LegalisirException(HttpStatus.BAD_REQUEST, "Nomor resi wajib diisi untuk pengiriman POS.");
        }

        permohonan.setStatus(Enums.StatusPermohonan.SELESAI);
        if (selesaiDto.getNomorResi() != null) {
            permohonan.setNomorResi(selesaiDto.getNomorResi());
        }

        PermohonanLegalisir updatedPermohonan = permohonanRepository.save(permohonan);
        return mapToDto(updatedPermohonan);
    }


    private PermohonanLegalisirDto mapToDto(PermohonanLegalisir permohonan) {
        PermohonanLegalisirDto dto = modelMapper.map(permohonan, PermohonanLegalisirDto.class);
        dto.setUserId(permohonan.getUser().getId());
        dto.setNamaPemohon(permohonan.getUser().getNama());


        if (permohonan.getIjazah() != null) {
            dto.setNomorDokumen(permohonan.getIjazah().getNomorIjazah());
        } else if (permohonan.getTranskrip() != null) {
            dto.setNomorDokumen(permohonan.getTranskrip().getNomorTranskrip());
        }

        return dto;
    }
}