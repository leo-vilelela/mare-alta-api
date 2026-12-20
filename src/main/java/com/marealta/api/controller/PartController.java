package com.marealta.api.controller;

import com.marealta.api.dto.PartRequest;
import com.marealta.api.dto.PartResponse;
import com.marealta.api.service.PartService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/parts")
public class PartController {

  private final PartService service;

  public PartController(PartService service) {
    this.service = service;
  }

  // READ (lista + filtros opcionais ?category=...&search=...)
  @GetMapping
  public List<PartResponse> list(
      @RequestParam(name = "category", required = false) String category,
      @RequestParam(name = "search",required = false) String search
  ) {
    return service.findAll(category, search);
  }

  // READ (detalhe por ID)
  @GetMapping("/{id}")
  public PartResponse getById(@PathVariable("id") Long id) {
    return service.findById(id);
  }

  // CREATE
  @PostMapping
  public ResponseEntity<PartResponse> create(@Valid @RequestBody PartRequest request) {
    PartResponse created = service.create(request);
    return ResponseEntity.status(HttpStatus.CREATED).body(created);
  }

  // UPDATE
  @PutMapping("/{id}")
  public PartResponse update(@PathVariable("id") Long id, @Valid @RequestBody PartRequest request) {
    return service.update(id, request);
  }

  // DELETE
  @DeleteMapping("/{id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void delete(@PathVariable("id") Long id) {
    service.delete(id);
  }
}