package com.shihui.rz.service.impl;

import com.shihui.rz.dto.DashboardView;
import com.shihui.rz.repository.AdditionLogRepository;
import com.shihui.rz.repository.AdditionTaskRepository;
import com.shihui.rz.repository.PreparationLogRepository;
import com.shihui.rz.repository.PreparationTaskRepository;
import com.shihui.rz.repository.RawMaterialRepository;
import com.shihui.rz.repository.StorageTankRepository;
import com.shihui.rz.service.DashboardService;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional(readOnly = true)
public class DashboardServiceImpl implements DashboardService {

    private final RawMaterialRepository materialRepo;
    private final PreparationTaskRepository prepTaskRepo;
    private final PreparationLogRepository prepLogRepo;
    private final AdditionTaskRepository addTaskRepo;
    private final AdditionLogRepository addLogRepo;
    private final StorageTankRepository tankRepo;

    public DashboardServiceImpl(RawMaterialRepository materialRepo,
                                PreparationTaskRepository prepTaskRepo,
                                PreparationLogRepository prepLogRepo,
                                AdditionTaskRepository addTaskRepo,
                                AdditionLogRepository addLogRepo,
                                StorageTankRepository tankRepo) {
        this.materialRepo = materialRepo;
        this.prepTaskRepo = prepTaskRepo;
        this.prepLogRepo = prepLogRepo;
        this.addTaskRepo = addTaskRepo;
        this.addLogRepo = addLogRepo;
        this.tankRepo = tankRepo;
    }

    @Override
    public DashboardView overview() {
        BigDecimal totalStock = materialRepo.findAll().stream()
                .map(item -> item.getQuantity() == null ? BigDecimal.ZERO : item.getQuantity())
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        Map<String, Object> board = new LinkedHashMap<>();
        board.put("materialCount", materialRepo.count());
        board.put("stockWeight", totalStock);
        board.put("prepTaskCount", prepTaskRepo.count());
        board.put("prepLogCount", prepLogRepo.count());
        board.put("additionTaskCount", addTaskRepo.count());
        board.put("additionLogCount", addLogRepo.count());
        board.put("tankCount", tankRepo.count());

        List<Map<String, Object>> recentPreparation = prepLogRepo.findAll(Sort.by(Sort.Direction.DESC, "createdAt")).stream()
                .limit(5)
                .map(log -> {
                    Map<String, Object> item = new LinkedHashMap<>();
                    item.put("id", log.getId());
                    item.put("taskName", log.getTask().getTaskName());
                    item.put("actualConcentration", log.getActualConcentration());
                    item.put("actualVolume", log.getActualVolume());
                    item.put("operatorName", log.getOperator().getDisplayName());
                    item.put("createdAt", log.getCreatedAt());
                    return item;
                })
                .toList();

        List<Map<String, Object>> recentAddition = addLogRepo.findAll(Sort.by(Sort.Direction.DESC, "createdAt")).stream()
                .limit(5)
                .map(log -> {
                    Map<String, Object> item = new LinkedHashMap<>();
                    item.put("id", log.getId());
                    item.put("taskName", log.getTask().getTargetPoint());
                    item.put("actualDose", log.getActualDose());
                    item.put("actualConcentration", log.getActualConcentration());
                    item.put("operatorName", log.getOperator().getDisplayName());
                    item.put("createdAt", log.getCreatedAt());
                    return item;
                })
                .toList();

        List<Map<String, Object>> tankSnapshot = tankRepo.findAll(Sort.by(Sort.Direction.ASC, "tankName")).stream()
                .map(tank -> {
                    Map<String, Object> item = new LinkedHashMap<>();
                    item.put("id", tank.getId());
                    item.put("tankName", tank.getTankName());
                    item.put("currentLevel", tank.getCurrentLevel());
                    item.put("temperature", tank.getTemperature());
                    item.put("status", tank.getStatus().name());
                    item.put("lastUpdated", tank.getLastUpdated());
                    return item;
                })
                .toList();

        return new DashboardView(board, recentPreparation, recentAddition, tankSnapshot);
    }
}
