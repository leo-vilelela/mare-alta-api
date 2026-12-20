package com.marealta.api.dto;

import com.marealta.api.entity.Part;

import java.time.OffsetDateTime;
import java.util.List;

public record PartResponse(
    Long id,
    String name,
    String category,
    String code,
    String image_url,
    String short_desc,
    String description,
    List<String> specs,
    OffsetDateTime created_at
) {
  public static PartResponse fromEntity(Part part) {
    return new PartResponse(
        part.getId(),
        part.getName(),
        part.getCategory(),
        part.getCode(),
        part.getImageUrl(),
        part.getShortDesc(),
        part.getDescription(),
        part.getSpecs(),
        part.getCreatedAt()
    );
  }
}