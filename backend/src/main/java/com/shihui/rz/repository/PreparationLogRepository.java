package com.shihui.rz.repository;

import com.shihui.rz.entity.PreparationLog;
import com.shihui.rz.entity.PreparationTask;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PreparationLogRepository extends JpaRepository<PreparationLog, Long> {
    long countByTask(PreparationTask task);
}

