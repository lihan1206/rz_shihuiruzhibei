package com.shihui.rz.service.impl;

import com.shihui.rz.dto.ReportSummaryView;
import com.shihui.rz.exception.BizException;
import com.shihui.rz.repository.AdditionLogRepository;
import com.shihui.rz.repository.PreparationLogRepository;
import com.shihui.rz.repository.RawMaterialRepository;
import com.shihui.rz.service.ReportService;
import com.shihui.rz.util.CsvKit;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional(readOnly = true)
public class ReportServiceImpl implements ReportService {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final RawMaterialRepository materialRepo;
    private final PreparationLogRepository prepLogRepo;
    private final AdditionLogRepository addLogRepo;

    public ReportServiceImpl(RawMaterialRepository materialRepo,
                             PreparationLogRepository prepLogRepo,
                             AdditionLogRepository addLogRepo) {
        this.materialRepo = materialRepo;
        this.prepLogRepo = prepLogRepo;
        this.addLogRepo = addLogRepo;
    }

    @Override
    public ReportSummaryView summary() {
        Map<String, Long> stats = new LinkedHashMap<>();
        stats.put("原料批次数", materialRepo.count());
        stats.put("制备记录数", prepLogRepo.count());
        stats.put("投加记录数", addLogRepo.count());

        List<Map<String, Object>> prepTrend = prepLogRepo.findAll(Sort.by(Sort.Direction.ASC, "createdAt")).stream()
                .map(log -> {
                    Map<String, Object> item = new LinkedHashMap<>();
                    item.put("name", log.getTask().getTaskName());
                    item.put("time", log.getCreatedAt().format(FMT));
                    item.put("value", log.getActualVolume());
                    return item;
                })
                .toList();

        List<Map<String, Object>> addTrend = addLogRepo.findAll(Sort.by(Sort.Direction.ASC, "createdAt")).stream()
                .map(log -> {
                    Map<String, Object> item = new LinkedHashMap<>();
                    item.put("name", log.getTask().getTargetPoint());
                    item.put("time", log.getCreatedAt().format(FMT));
                    item.put("value", log.getActualDose());
                    return item;
                })
                .toList();

        return new ReportSummaryView(stats, prepTrend, addTrend);
    }

    @Override
    public byte[] exportCsv(String type) {
        return switch (type) {
            case "material" -> exportMaterial();
            case "prepare" -> exportPrepare();
            case "addition" -> exportAddition();
            default -> throw new BizException("暂不支持该导出类型");
        };
    }

    private byte[] exportMaterial() {
        List<String[]> rows = materialRepo.findAll(Sort.by(Sort.Direction.DESC, "createdAt")).stream()
                .map(item -> new String[]{
                        String.valueOf(item.getId()),
                        item.getBatchNo(),
                        item.getMaterialName(),
                        item.getQuantity().toPlainString(),
                        item.getUnit(),
                        item.getStorageLocation(),
                        item.getOperator().getDisplayName(),
                        item.getCreatedAt().format(FMT)
                }).toList();
        return CsvKit.build(new String[]{"编号", "批次号", "原料名称", "数量", "单位", "存放位置", "操作人", "入库时间"}, rows);
    }

    private byte[] exportPrepare() {
        List<String[]> rows = prepLogRepo.findAll(Sort.by(Sort.Direction.DESC, "createdAt")).stream()
                .map(item -> new String[]{
                        String.valueOf(item.getId()),
                        item.getTask().getTaskName(),
                        item.getActualConcentration().toPlainString(),
                        item.getActualVolume().toPlainString(),
                        item.getWaterAdded().toPlainString(),
                        String.valueOf(item.getMixingTime()),
                        item.getOperator().getDisplayName(),
                        item.getCreatedAt().format(FMT)
                }).toList();
        return CsvKit.build(new String[]{"编号", "制备任务", "实际浓度", "实际体积", "加水量", "搅拌时长", "操作人", "记录时间"}, rows);
    }

    private byte[] exportAddition() {
        List<String[]> rows = addLogRepo.findAll(Sort.by(Sort.Direction.DESC, "createdAt")).stream()
                .map(item -> new String[]{
                        String.valueOf(item.getId()),
                        item.getTask().getTargetPoint(),
                        item.getActualDose().toPlainString(),
                        item.getActualConcentration().toPlainString(),
                        item.getOperator().getDisplayName(),
                        item.getCreatedAt().format(FMT)
                }).toList();
        return CsvKit.build(new String[]{"编号", "投加点", "实际投加量", "实际浓度", "操作人", "记录时间"}, rows);
    }
}
