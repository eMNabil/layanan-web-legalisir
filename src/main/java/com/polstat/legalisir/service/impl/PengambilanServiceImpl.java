package com.polstat.legalisir.service.impl;

import com.polstat.legalisir.dto.CreatePermohonanPengambilanDto;
import com.polstat.legalisir.dto.PengambilanSelesaiDto;
import com.polstat.legalisir.dto.PermohonanPengambilanDto;
import com.polstat.legalisir.exception.LegalisirException;
import com.polstat.legalisir.exception.ResourceNotFoundException;
import com.polstat.legalisir.model.Enums;
import com.polstat.legalisir.model.Ijazah;
import com.polstat.legalisir.model.PermohonanPengambilanIjazah;
import com.polstat.legalisir.model.Transkrip;
import com.polstat.legalisir.model.User;
import com.polstat.legalisir.repository.IjazahRepository;
import com.polstat.legalisir.repository.PermohonanPengambilanIjazahRepository;
import com.polstat.legalisir.repository.TranskripRepository;
import com.polstat.legalisir.repository.UserRepository;
import com.polstat.legalisir.service.PengambilanService;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PengambilanServiceImpl implements PengambilanService {

    private final PermohonanPengambilanIjazahRepository permohonanRepository;
    private final UserRepository userRepository;
    private final IjazahRepository ijazahRepository;
    private final TranskripRepository transkripRepository;
    private final ModelMapper modelMapper;

    @Override
    @Transactional
    public PermohonanPengambilanDto createPermohonanPengambilan(User user, CreatePermohonanPengambilanDto createDto) {


        if (createDto.getMetodePengambilan() == Enums.MetodePengambilan.POS &&
                (createDto.getAlamatPengiriman() == null || createDto.getAlamatPengiriman().isEmpty())) {
            throw new LegalisirException(HttpStatus.BAD_REQUEST, "Alamat pengiriman wajib diisi untuk metode POS");
        }
        if (createDto.getMetodePengambilan() == Enums.MetodePengambilan.PERWAKILAN &&
                (createDto.getSuratKuasaPath() == null || createDto.getSuratKuasaPath().isEmpty())) {
            throw new LegalisirException(HttpStatus.BAD_REQUEST, "Surat kuasa wajib diupload untuk metode perwakilan");
        }


        PermohonanPengambilanIjazah.PermohonanPengambilanIjazahBuilder permohonanBuilder = PermohonanPengambilanIjazah.builder()
                .user(user)
                .jenisDokumen(createDto.getJenisDokumen())
                .metodePengambilan(createDto.getMetodePengambilan())
                .alamatPengiriman(createDto.getAlamatPengiriman())
                .suratKuasaPath(createDto.getSuratKuasaPath());


        if (createDto.getJenisDokumen() == Enums.JenisDokumen.IJAZAH) {

            Ijazah ijazah = ijazahRepository.findByUserId(user.getId())
                    .orElseThrow(() -> new LegalisirException(HttpStatus.NOT_FOUND, "Data Ijazah Asli Anda tidak ditemukan. Hubungi Admin."));

            permohonanBuilder.ijazah(ijazah);

        } else if (createDto.getJenisDokumen() == Enums.JenisDokumen.TRANSKRIP) {

            Transkrip transkrip = transkripRepository.findByUserId(user.getId())
                    .orElseThrow(() -> new LegalisirException(HttpStatus.NOT_FOUND, "Data Transkrip Asli Anda tidak ditemukan. Hubungi Admin."));

            permohonanBuilder.transkrip(transkrip);
        }


        PermohonanPengambilanIjazah savedPermohonan = permohonanRepository.save(permohonanBuilder.build());
        return mapToDto(savedPermohonan);
    }

    @Override
    public List<PermohonanPengambilanDto> getPermohonanPengambilanByUserId(Long userId) {

        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException("User", "id", userId);
        }
        List<PermohonanPengambilanIjazah> permohonans = permohonanRepository.findAllByUserId(userId);
        return permohonans.stream().map(this::mapToDto).collect(Collectors.toList());
    }

    @Override
    public List<PermohonanPengambilanDto> getAllPermohonanPengambilan() {

        return permohonanRepository.findAll().stream().map(this::mapToDto).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public PermohonanPengambilanDto verifikasiPermohonanPengambilan(Long permohonanId) {

        PermohonanPengambilanIjazah permohonan = permohonanRepository.findById(permohonanId)
                .orElseThrow(() -> new ResourceNotFoundException("Permohonan Pengambilan", "id", permohonanId));
        if (permohonan.getStatus() != Enums.StatusPermohonan.DIAJUKAN) {
            throw new LegalisirException(HttpStatus.BAD_REQUEST, "Hanya permohonan dengan status DIAJUKAN yang bisa diverifikasi.");
        }
        permohonan.setStatus(Enums.StatusPermohonan.DIVERIFIKASI);
        PermohonanPengambilanIjazah updatedPermohonan = permohonanRepository.save(permohonan);
        return mapToDto(updatedPermohonan);
    }

    @Override
    @Transactional
    public PermohonanPengambilanDto selesaikanPermohonanPengambilan(Long permohonanId, PengambilanSelesaiDto selesaiDto) {

        PermohonanPengambilanIjazah permohonan = permohonanRepository.findById(permohonanId)
                .orElseThrow(() -> new ResourceNotFoundException("Permohonan Pengambilan", "id", permohonanId));
        if (permohonan.getStatus() != Enums.StatusPermohonan.DIVERIFIKASI) {
            throw new LegalisirException(HttpStatus.BAD_REQUEST, "Permohonan belum diverifikasi.");
        }
        if (permohonan.getMetodePengambilan() == Enums.MetodePengambilan.POS &&
                (selesaiDto.getNomorResi() == null || selesaiDto.getNomorResi().isEmpty())) {
            throw new LegalisirException(HttpStatus.BAD_REQUEST, "Nomor resi wajib diisi untuk pengiriman POS.");
        }
        permohonan.setStatus(Enums.StatusPermohonan.SELESAI);
        if (selesaiDto.getNomorResi() != null) {
            permohonan.setNomorResi(selesaiDto.getNomorResi());
        }
        PermohonanPengambilanIjazah updatedPermohonan = permohonanRepository.save(permohonan);
        return mapToDto(updatedPermohonan);
    }


    private PermohonanPengambilanDto mapToDto(PermohonanPengambilanIjazah permohonan) {
        PermohonanPengambilanDto dto = modelMapper.map(permohonan, PermohonanPengambilanDto.class);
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