package com.shihui.rz.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PreparationLogForm(
        @NotNull(message = "请选择制备任务")
        Long taskId,
        @NotNull(message = "请输入实际浓度")
        @DecimalMin(value = "0.01", message = "实际浓度必须大于0")
        BigDecimal actualConcentration,
        @NotNull(message = "请输入实际体积")
        @DecimalMin(value = "0.01", message = "实际体积必须大于0")
        BigDecimal actualVolume,
        @NotNull(message = "请输入加水量")
        @DecimalMin(value = "0.01", message = "加水量必须大于0")
        BigDecimal waterAdded,
        @NotNull(message = "请输入搅拌时间")
        Integer mixingTime,
        @NotNull(message = "请选择开始时间")
        LocalDateTime startTime,
        @NotNull(message = "请选择结束时间")
        LocalDateTime endTime,
        @Size(max = 300, message = "备注不超过300字")
        String notes
) {
}

