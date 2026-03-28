package com.shihui.rz.service.impl;

import com.shihui.rz.dto.TankForm;
import com.shihui.rz.entity.StorageTank;
import com.shihui.rz.exception.BizException;
import com.shihui.rz.repository.StorageTankRepository;
import com.shihui.rz.service.TankService;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional
public class TankServiceImpl implements TankService {

    private final StorageTankRepository tankRepo;

    public TankServiceImpl(StorageTankRepository tankRepo) {
        this.tankRepo = tankRepo;
    }

    @Override
    public List<Map<String, Object>> all() {
        return tankRepo.findAll(Sort.by(Sort.Direction.ASC, "tankName")).stream()
                .map(this::toMap)
                .toList();
    }

    @Override
    public void save(Long id, TankForm form) {
        StorageTank tank = id == null ? new StorageTank() : tankRepo.findById(id)
                .orElseThrow(() -> new BizException("储罐信息不存在"));
        tank.setTankName(form.tankName());
        tank.setCurrentLevel(form.currentLevel());
        tank.setTemperature(form.temperature());
        tank.setStatus(form.status());
        tank.setLastUpdated(LocalDateTime.now());
        tankRepo.save(tank);
    }

    @Override
    public void remove(Long id) {
        tankRepo.delete(tankRepo.findById(id).orElseThrow(() -> new BizException("储罐信息不存在")));
    }

    private Map<String, Object> toMap(StorageTank tank) {
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("id", tank.getId());
        row.put("tankName", tank.getTankName());
        row.put("currentLevel", tank.getCurrentLevel());
        row.put("temperature", tank.getTemperature());
        row.put("status", tank.getStatus().name());
        row.put("lastUpdated", tank.getLastUpdated());
        return row;
    }
}
