package com.marealta.api.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.List;

public record PartRequest(
    @NotBlank @Size(max = 160) String name,
    @NotBlank @Size(max = 80) String category,
    @NotBlank @Size(max = 80) String code,
    @NotBlank @JsonAlias("image") String image_url,
    @NotBlank @JsonAlias("shortDesc") String short_desc,
    @NotBlank String description,
    List<String> specs
) {}