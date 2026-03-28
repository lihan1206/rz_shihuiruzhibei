package com.shihui.rz.service.impl;

import com.shihui.rz.dto.MaterialForm;
import com.shihui.rz.entity.RawMaterial;
import com.shihui.rz.exception.BizException;
import com.shihui.rz.repository.RawMaterialRepository;
import com.shihui.rz.security.SecurityHelper;
import com.shihui.rz.service.MaterialService;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional
public class MaterialServiceImpl implements MaterialService {

    private final RawMaterialRepository materialRepo;
    private final SecurityHelper securityHelper;

    public MaterialServiceImpl(RawMaterialRepository materialRepo, SecurityHelper securityHelper) {
        this.materialRepo = materialRepo;
        this.securityHelper = securityHelper;
    }

    @Override
    public List<Map<String, Object>> all() {
        return materialRepo.findAll(Sort.by(Sort.Direction.DESC, "createdAt")).stream()
                .map(this::toRow)
                .toList();
    }

    @Override
    public void create(MaterialForm form) {
        if (materialRepo.existsByBatchNo(form.batchNo())) {
            throw new BizException("批次号已存在，请更换后再提交");
        }
        RawMaterial item = new RawMaterial();
        fillMaterial(item, form);
        item.setOperator(securityHelper.currentUser());
        materialRepo.save(item);
    }

    @Override
    public void update(Long id, MaterialForm form) {
        RawMaterial item = fetch(id);
        if (!item.getBatchNo().equals(form.batchNo()) && materialRepo.existsByBatchNo(form.batchNo())) {
            throw new BizException("批次号已存在，请更换后再提交");
        }
        fillMaterial(item, form);
        materialRepo.save(item);
    }

    @Override
    public void remove(Long id) {
        materialRepo.delete(fetch(id));
    }

    private RawMaterial fetch(Long id) {
        return materialRepo.findById(id).orElseThrow(() -> new BizException("原料记录不存在"));
    }

    private void fillMaterial(RawMaterial item, MaterialForm form) {
        item.setBatchNo(form.batchNo());
        item.setMaterialName(form.materialName());
        item.setQuantity(form.quantity());
        item.setUnit(form.unit());
        item.setStorageLocation(form.storageLocation());
    }

    private Map<String, Object> toRow(RawMaterial item) {
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("id", item.getId());
        row.put("batchNo", item.getBatchNo());
        row.put("materialName", item.getMaterialName());
        row.put("quantity", item.getQuantity());
        row.put("unit", item.getUnit());
        row.put("storageLocation", item.getStorageLocation());
        row.put("createdAt", item.getCreatedAt());
        row.put("operatorName", item.getOperator().getDisplayName());
        return row;
    }
}
