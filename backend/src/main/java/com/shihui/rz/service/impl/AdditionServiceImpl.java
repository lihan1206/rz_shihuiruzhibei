package com.shihui.rz.service.impl;

import com.shihui.rz.dto.AdditionLogForm;
import com.shihui.rz.dto.AdditionTaskForm;
import com.shihui.rz.entity.AdditionLog;
import com.shihui.rz.entity.AdditionTask;
import com.shihui.rz.exception.BizException;
import com.shihui.rz.repository.AdditionLogRepository;
import com.shihui.rz.repository.AdditionTaskRepository;
import com.shihui.rz.security.SecurityHelper;
import com.shihui.rz.service.AdditionService;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional
public class AdditionServiceImpl implements AdditionService {

    private final AdditionTaskRepository taskRepo;
    private final AdditionLogRepository logRepo;
    private final SecurityHelper securityHelper;

    public AdditionServiceImpl(AdditionTaskRepository taskRepo,
                               AdditionLogRepository logRepo,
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
    public void saveTask(Long id, AdditionTaskForm form) {
        AdditionTask task = id == null ? new AdditionTask() : taskRepo.findById(id)
                .orElseThrow(() -> new BizException("投加任务不存在"));
        task.setTargetPoint(form.targetPoint());
        task.setTargetConcentration(form.targetConcentration());
        task.setTargetDose(form.targetDose());
        task.setExpectedTime(form.expectedTime());
        task.setStatus(form.status());
        if (task.getCreatedBy() == null) {
            task.setCreatedBy(securityHelper.currentUser());
        }
        taskRepo.save(task);
    }

    @Override
    public void saveLog(Long id, AdditionLogForm form) {
        if (form.endTime().isBefore(form.startTime())) {
            throw new BizException("结束时间不能早于开始时间");
        }
        AdditionTask task = taskRepo.findById(form.taskId()).orElseThrow(() -> new BizException("投加任务不存在"));
        AdditionLog log = id == null ? new AdditionLog() : logRepo.findById(id)
                .orElseThrow(() -> new BizException("投加记录不存在"));
        log.setTask(task);
        log.setActualDose(form.actualDose());
        log.setActualConcentration(form.actualConcentration());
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
        AdditionTask task = taskRepo.findById(id).orElseThrow(() -> new BizException("投加任务不存在"));
        if (logRepo.countByTask(task) > 0) {
            throw new BizException("该任务已有投加记录，暂不允许删除");
        }
        taskRepo.delete(task);
    }

    @Override
    public void removeLog(Long id) {
        logRepo.delete(logRepo.findById(id).orElseThrow(() -> new BizException("投加记录不存在")));
    }

    private Map<String, Object> taskMap(AdditionTask task) {
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("id", task.getId());
        row.put("targetPoint", task.getTargetPoint());
        row.put("targetConcentration", task.getTargetConcentration());
        row.put("targetDose", task.getTargetDose());
        row.put("expectedTime", task.getExpectedTime());
        row.put("status", task.getStatus().name());
        row.put("createdAt", task.getCreatedAt());
        row.put("creatorName", task.getCreatedBy().getDisplayName());
        return row;
    }

    private Map<String, Object> logMap(AdditionLog log) {
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("id", log.getId());
        row.put("taskId", log.getTask().getId());
        row.put("taskName", log.getTask().getTargetPoint());
        row.put("actualDose", log.getActualDose());
        row.put("actualConcentration", log.getActualConcentration());
        row.put("startTime", log.getStartTime());
        row.put("endTime", log.getEndTime());
        row.put("notes", log.getNotes());
        row.put("createdAt", log.getCreatedAt());
        row.put("operatorName", log.getOperator().getDisplayName());
        return row;
    }
}
