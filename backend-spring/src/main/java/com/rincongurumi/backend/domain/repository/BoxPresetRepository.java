package com.rincongurumi.backend.domain.repository;

import com.rincongurumi.backend.domain.entity.BoxPreset;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BoxPresetRepository extends JpaRepository<BoxPreset, String> {
}
