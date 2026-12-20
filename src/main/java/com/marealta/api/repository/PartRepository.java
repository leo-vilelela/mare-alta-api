package com.marealta.api.repository;

import com.marealta.api.entity.Part;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PartRepository extends JpaRepository<Part, Long> {
  boolean existsByCode(String code);
  boolean existsByCodeAndIdNot(String code, Long id);
  List<Part> findAllByOrderByIdAsc();
}