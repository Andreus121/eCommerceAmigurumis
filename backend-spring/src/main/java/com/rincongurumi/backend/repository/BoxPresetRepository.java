package com.rincongurumi.backend.repository;

import com.rincongurumi.backend.entity.BoxPreset;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BoxPresetRepository extends JpaRepository<BoxPreset, String> {
}
