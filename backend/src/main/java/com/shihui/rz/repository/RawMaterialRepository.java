package com.shihui.rz.repository;

import com.shihui.rz.entity.RawMaterial;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RawMaterialRepository extends JpaRepository<RawMaterial, Long> {
    boolean existsByBatchNo(String batchNo);
}

