package com.marealta.api.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "parts")
public class Part {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false, length = 160)
  private String name;

  @Column(nullable = false, length = 80)
  private String category;

  @Column(nullable = false, unique = true, length = 80)
  private String code;

  @Column(name = "image_url", nullable = false, columnDefinition = "TEXT")
  private String imageUrl;

  @Column(name = "short_desc", nullable = false, columnDefinition = "TEXT")
  private String shortDesc;

  @Column(nullable = false, columnDefinition = "TEXT")
  private String description;

  @JdbcTypeCode(SqlTypes.JSON)
  @Column(nullable = false, columnDefinition = "jsonb")
  private List<String> specs = new ArrayList<>();

  @Column(name = "created_at", insertable = false, updatable = false)
  private OffsetDateTime createdAt;

  public Long getId() { return id; }
  public void setId(Long id) { this.id = id; }

  public String getName() { return name; }
  public void setName(String name) { this.name = name; }

  public String getCategory() { return category; }
  public void setCategory(String category) { this.category = category; }

  public String getCode() { return code; }
  public void setCode(String code) { this.code = code; }

  public String getImageUrl() { return imageUrl; }
  public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

  public String getShortDesc() { return shortDesc; }
  public void setShortDesc(String shortDesc) { this.shortDesc = shortDesc; }

  public String getDescription() { return description; }
  public void setDescription(String description) { this.description = description; }

  public List<String> getSpecs() { return specs; }
  public void setSpecs(List<String> specs) { this.specs = specs; }

  public OffsetDateTime getCreatedAt() { return createdAt; }
}