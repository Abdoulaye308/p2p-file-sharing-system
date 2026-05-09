package com.p2p.p2p_node.controller;

import com.p2p.p2p_node.service.FileService;
import com.p2p.p2p_node.service.LogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

@RestController
@RequestMapping("/files")
public class FileController {

    @Autowired
    private FileService fileService;

    @Autowired
    private LogService logService;

    //upload
    @PostMapping("/{filename}")
    public ResponseEntity<String> upload(
            @PathVariable String filename,
            @RequestBody byte[] data,
            @RequestHeader(value = "X-REPLICATION", required = false) String replicationHeader) {

        // Décoder le nom du fichier pour les caractères spéciaux
        String decodedFilename = URLDecoder.decode(filename, StandardCharsets.UTF_8);

        boolean isReplication = replicationHeader != null;
        fileService.saveFile(decodedFilename, data, isReplication);

        return ResponseEntity.ok("OK");
    }

    // Download plus recherche réseau
    @GetMapping("/{filename}")
    public ResponseEntity<byte[]> download(
            @PathVariable String filename,
            @RequestHeader(value = "X-SEARCH", required = false) String searchHeader) {

        // Décoder le nom du fichier
        String decodedFilename = URLDecoder.decode(filename, StandardCharsets.UTF_8);

        boolean isSearchRequest = searchHeader != null;
        byte[] data = fileService.getFile(decodedFilename, isSearchRequest);

        String contentType = getContentType(decodedFilename);

        // Encoder le nom pour le Content-Disposition
        String encodedFilename = URLEncoder.encode(decodedFilename, StandardCharsets.UTF_8)
                .replaceAll("\\+", "%20");

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType))
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename*=UTF-8''" + encodedFilename)
                .body(data);
    }

    // pour détecter le type de fichier
    private String getContentType(String filename) {
        if (filename.endsWith(".png")) return "image/png";
        if (filename.endsWith(".jpg") || filename.endsWith(".jpeg")) return "image/jpeg";
        if (filename.endsWith(".gif")) return "image/gif";
        if (filename.endsWith(".webp")) return "image/webp";
        if (filename.endsWith(".bmp")) return "image/bmp";
        if (filename.endsWith(".txt")) return "text/plain; charset=UTF-8";
        if (filename.endsWith(".json")) return "application/json; charset=UTF-8";
        if (filename.endsWith(".html")) return "text/html; charset=UTF-8";
        if (filename.endsWith(".css")) return "text/css; charset=UTF-8";
        if (filename.endsWith(".js")) return "application/javascript; charset=UTF-8";
        if (filename.endsWith(".doc")) return "application/msword";
        if (filename.endsWith(".docx")) return "application/vnd.openxmlformats-officedocument.wordprocessingml.document";
        if (filename.endsWith(".pdf")) return "application/pdf";
        if (filename.endsWith(".mp4")) return "video/mp4";
        if (filename.endsWith(".avi")) return "video/x-msvideo";
        if (filename.endsWith(".mkv")) return "video/x-matroska";
        if (filename.endsWith(".mov")) return "video/quicktime";
        if (filename.endsWith(".mp3")) return "audio/mpeg";
        if (filename.endsWith(".wav")) return "audio/wav";
        return "application/octet-stream";
    }


    @GetMapping("/logs")
    public List<String> logs() {
        return logService.getLogs();
    }

    @GetMapping("/history")
    public List<String> history() {
        return logService.getHistory();
    }

    @GetMapping("/local")
    public List<String> listFiles() {
        return fileService.listLocalFiles();
    }
}