package com.marealta.api.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.regex.Pattern;

@Service
public class ImageStorageService {

  private static final long MAX_BYTES = 10 * 1024 * 1024;
  private static final Pattern SAFE_NAME = Pattern.compile("^[A-Za-z0-9._-]+$");
  private static final Map<String, String> EXT_BY_CONTENT_TYPE = Map.of(
      "image/jpeg", ".jpg",
      "image/png", ".png",
      "image/webp", ".webp",
      "image/gif", ".gif");

  private final Path directory;

  public ImageStorageService(@Value("${app.images.dir:/data/images}") String dir) {
    this.directory = Path.of(dir).toAbsolutePath().normalize();
  }

  public String save(MultipartFile file) {
    if (file == null || file.isEmpty()) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Envie um arquivo de imagem.");
    }
    if (file.getSize() > MAX_BYTES) {
      throw new ResponseStatusException(HttpStatus.PAYLOAD_TOO_LARGE, "A imagem deve ter no máximo 10 MB.");
    }
    String contentType = file.getContentType() == null ? "" : file.getContentType().toLowerCase(Locale.ROOT);
    String ext = EXT_BY_CONTENT_TYPE.get(contentType);
    if (ext == null) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Formato não suportado. Use JPG, PNG, WEBP ou GIF.");
    }

    String filename = UUID.randomUUID() + ext;
    try {
      Files.createDirectories(directory);
      Path target = directory.resolve(filename).normalize();
      try (var in = file.getInputStream()) {
        Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
      }
      return filename;
    } catch (IOException e) {
      throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Não foi possível salvar a imagem.", e);
    }
  }

  public Path resolve(String filename) {
    if (filename == null || !SAFE_NAME.matcher(filename).matches() || filename.contains("..")) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Nome de imagem inválido.");
    }
    Path path = directory.resolve(filename).normalize();
    if (!path.startsWith(directory) || !Files.isRegularFile(path)) {
      throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Imagem não encontrada.");
    }
    return path;
  }

  public String contentType(Path path) {
    String name = path.getFileName().toString().toLowerCase(Locale.ROOT);
    if (name.endsWith(".png")) return "image/png";
    if (name.endsWith(".webp")) return "image/webp";
    if (name.endsWith(".gif")) return "image/gif";
    return "image/jpeg";
  }

  public List<String> list() {
    try {
      Files.createDirectories(directory);
      try (var stream = Files.list(directory)) {
        return stream.filter(Files::isRegularFile)
            .map(p -> p.getFileName().toString())
            .filter(n -> SAFE_NAME.matcher(n).matches())
            .sorted()
            .toList();
      }
    } catch (IOException e) {
      throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Não foi possível listar as imagens.", e);
    }
  }
}
