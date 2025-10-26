package com.polstat.legalisir.controller;

import com.polstat.legalisir.storage.StorageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@RestController
@RequestMapping("/api/files")
@Tag(name = "7. File Upload/Download", description = "Endpoint utilitas untuk mengelola file.")
@SecurityRequirement(name = "bearerAuth")
public class FileUploadController {

    private final StorageService storageService;

    public FileUploadController(StorageService storageService) {
        this.storageService = storageService;
    }

    @Operation(summary = "Upload File Baru", description = "Mengunggah file (misal: surat kuasa) ke server. Mengembalikan nama file unik yang disimpan.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "File berhasil diupload",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(type = "object", example = "{\"filePath\": \"uuid-namafile.pdf\"}"))),
            @ApiResponse(responseCode = "400", description = "Bad Request (File kosong atau terlalu besar)", content = @Content),
            @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content)
    })
    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Map<String, String>> handleFileUpload(
            @Parameter(description = "File yang akan diupload", required = true)
            @RequestParam("file") MultipartFile file) {
        String filename = storageService.store(file);
        Map<String, String> response = Map.of("filePath", filename);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @Operation(summary = "Download/Lihat File", description = "Mengambil file yang sudah diupload berdasarkan nama uniknya.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "File berhasil diambil",
                    content = @Content(mediaType = MediaType.APPLICATION_OCTET_STREAM_VALUE)),
            @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content),
            @ApiResponse(responseCode = "404", description = "File tidak ditemukan", content = @Content)
    })
    @GetMapping("/{filename:.+}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Resource> serveFile(
            @Parameter(description = "Nama file unik yang didapat saat upload")
            @PathVariable String filename) {
        Resource file = storageService.loadAsResource(filename);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + file.getFilename() + "\"")
                .body(file);
    }
}