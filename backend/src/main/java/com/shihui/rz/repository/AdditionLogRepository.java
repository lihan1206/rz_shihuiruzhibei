package com.shihui.rz.repository;

import com.shihui.rz.entity.AdditionLog;
import com.shihui.rz.entity.AdditionTask;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AdditionLogRepository extends JpaRepository<AdditionLog, Long> {
    long countByTask(AdditionTask task);
}

