package com.marealta.api.controller;

import com.marealta.api.service.ImageStorageService;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Path;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/images")
public class ImageController {

  private final ImageStorageService storage;

  public ImageController(ImageStorageService storage) {
    this.storage = storage;
  }

  @GetMapping
  public List<String> list() {
    return storage.list();
  }

  @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
  public ResponseEntity<Map<String, String>> upload(@RequestParam("file") MultipartFile file) {
    String filename = storage.save(file);
    return ResponseEntity.status(HttpStatus.CREATED)
        .body(Map.of("filename", filename, "url", "/api/images/" + filename));
  }

  @GetMapping("/{filename}")
  public ResponseEntity<Resource> get(@PathVariable("filename") String filename) {
    Path path = storage.resolve(filename);
    return ResponseEntity.ok()
        .contentType(MediaType.parseMediaType(storage.contentType(path)))
        .header(HttpHeaders.CACHE_CONTROL, "public, max-age=31536000, immutable")
        .body(new FileSystemResource(path));
  }
}
