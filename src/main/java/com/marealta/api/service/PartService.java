package com.marealta.api.service;

import com.marealta.api.dto.PartRequest;
import com.marealta.api.dto.PartResponse;
import com.marealta.api.entity.Part;
import com.marealta.api.repository.PartRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class PartService {

  private final PartRepository repository;

  public PartService(PartRepository repository) {
    this.repository = repository;
  }

  @Transactional(readOnly = true)
  public List<PartResponse> findAll(String category, String search) {
    return repository.findAllByOrderByIdAsc().stream()
        .filter(part -> category == null || category.isBlank() || category.equalsIgnoreCase("todas")
            || part.getCategory().equalsIgnoreCase(category.trim()))
        .filter(part -> {
          if (search == null || search.isBlank()) return true;
          String q = search.trim().toLowerCase();
          return part.getName().toLowerCase().contains(q)
              || part.getCode().toLowerCase().contains(q)
              || part.getDescription().toLowerCase().contains(q);
        })
        .map(PartResponse::fromEntity)
        .toList();
  }

  @Transactional(readOnly = true)
  public PartResponse findById(Long id) {
    return PartResponse.fromEntity(getOrThrow(id));
  }

  @Transactional
  public PartResponse create(PartRequest request) {
    if (repository.existsByCode(request.code().trim())) {
      throw new ResponseStatusException(HttpStatus.CONFLICT, "Já existe uma peça com esse código.");
    }

    Part part = new Part();
    applyRequest(part, request);
    return PartResponse.fromEntity(repository.save(part));
  }

  @Transactional
  public PartResponse update(Long id, PartRequest request) {
    Part part = getOrThrow(id);
    if (repository.existsByCodeAndIdNot(request.code().trim(), id)) {
      throw new ResponseStatusException(HttpStatus.CONFLICT, "Outro cadastro já usa esse código.");
    }

    applyRequest(part, request);
    return PartResponse.fromEntity(repository.save(part));
  }

  @Transactional
  public void delete(Long id) {
    Part part = getOrThrow(id);
    repository.delete(part);
  }

  private Part getOrThrow(Long id) {
    return repository.findById(id)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Peça não encontrada."));
  }

  private void applyRequest(Part part, PartRequest request) {
    part.setName(request.name().trim());
    part.setCategory(request.category().trim());
    part.setCode(request.code().trim());
    part.setImageUrl(request.image_url().trim());
    part.setShortDesc(request.short_desc().trim());
    part.setDescription(request.description().trim());
    part.setSpecs(request.specs() != null ? request.specs() : List.of());
  }
}