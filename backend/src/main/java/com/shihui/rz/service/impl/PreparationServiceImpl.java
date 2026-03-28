package com.shihui.rz.service.impl;

import com.shihui.rz.dto.PreparationLogForm;
import com.shihui.rz.dto.PreparationTaskForm;
import com.shihui.rz.entity.PreparationLog;
import com.shihui.rz.entity.PreparationTask;
import com.shihui.rz.exception.BizException;
import com.shihui.rz.repository.PreparationLogRepository;
import com.shihui.rz.repository.PreparationTaskRepository;
import com.shihui.rz.security.SecurityHelper;
import com.shihui.rz.service.PreparationService;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional
public class PreparationServiceImpl implements PreparationService {

    private final PreparationTaskRepository taskRepo;
    private final PreparationLogRepository logRepo;
    private final SecurityHelper securityHelper;

    public PreparationServiceImpl(PreparationTaskRepository taskRepo,
                                  PreparationLogRepository logRepo,
                                  SecurityHelper securityHelper) {
        this.taskRepo = taskRepo;
        this.logRepo = logRepo;
        this.securityHelper = securityHelper;
    }

    @Override
    public List<Map<String, Object>> taskRows() {
        return taskRepo.findAll(Sort.by(Sort.Direction.DESC, "createdAt")).stream()
                .map(this::taskMap)
                .toList();
    }

    @Override
    public List<Map<String, Object>> logRows() {
        return logRepo.findAll(Sort.by(Sort.Direction.DESC, "createdAt")).stream()
                .map(this::logMap)
                .toList();
    }

    @Override
    public void saveTask(Long id, PreparationTaskForm form) {
        if (form.expectedEndTime().isBefore(form.expectedStartTime())) {
            throw new BizException("预计结束时间不能早于开始时间");
        }
        PreparationTask task = id == null ? new PreparationTask() : taskRepo.findById(id)
                .orElseThrow(() -> new BizException("制备任务不存在"));
        task.setTaskName(form.taskName());
        task.setTargetConcentration(form.targetConcentration());
        task.setTargetVolume(form.targetVolume());
        task.setExpectedStartTime(form.expectedStartTime());
        task.setExpectedEndTime(form.expectedEndTime());
        task.setStatus(form.status());
        if (task.getCreatedBy() == null) {
            task.setCreatedBy(securityHelper.currentUser());
        }
        taskRepo.save(task);
    }

    @Override
    public void saveLog(Long id, PreparationLogForm form) {
        if (form.endTime().isBefore(form.startTime())) {
            throw new BizException("结束时间不能早于开始时间");
        }
        PreparationTask task = taskRepo.findById(form.taskId()).orElseThrow(() -> new BizException("制备任务不存在"));
        PreparationLog log = id == null ? new PreparationLog() : logRepo.findById(id)
                .orElseThrow(() -> new BizException("制备记录不存在"));
        log.setTask(task);
        log.setActualConcentration(form.actualConcentration());
        log.setActualVolume(form.actualVolume());
        log.setWaterAdded(form.waterAdded());
        log.setMixingTime(form.mixingTime());
        log.setStartTime(form.startTime());
        log.setEndTime(form.endTime());
        log.setNotes(form.notes());
        log.setOperator(securityHelper.currentUser());
        logRepo.save(log);

        task.setStatus(com.shihui.rz.enums.TaskStatus.COMPLETED);
        taskRepo.save(task);
    }

    @Override
    public void removeTask(Long id) {
        PreparationTask task = taskRepo.findById(id).orElseThrow(() -> new BizException("制备任务不存在"));
        if (logRepo.countByTask(task) > 0) {
            throw new BizException("该任务已有制备记录，暂不允许删除");
        }
        taskRepo.delete(task);
    }

    @Override
    public void removeLog(Long id) {
        logRepo.delete(logRepo.findById(id).orElseThrow(() -> new BizException("制备记录不存在")));
    }

    private Map<String, Object> taskMap(PreparationTask task) {
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("id", task.getId());
        row.put("taskName", task.getTaskName());
        row.put("targetConcentration", task.getTargetConcentration());
        row.put("targetVolume", task.getTargetVolume());
        row.put("expectedStartTime", task.getExpectedStartTime());
        row.put("expectedEndTime", task.getExpectedEndTime());
        row.put("status", task.getStatus().name());
        row.put("createdAt", task.getCreatedAt());
        row.put("creatorName", task.getCreatedBy().getDisplayName());
        return row;
    }

    private Map<String, Object> logMap(PreparationLog log) {
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("id", log.getId());
        row.put("taskId", log.getTask().getId());
        row.put("taskName", log.getTask().getTaskName());
        row.put("actualConcentration", log.getActualConcentration());
        row.put("actualVolume", log.getActualVolume());
        row.put("waterAdded", log.getWaterAdded());
        row.put("mixingTime", log.getMixingTime());
        row.put("startTime", log.getStartTime());
        row.put("endTime", log.getEndTime());
        row.put("notes", log.getNotes());
        row.put("createdAt", log.getCreatedAt());
        row.put("operatorName", log.getOperator().getDisplayName());
        return row;
    }
}
