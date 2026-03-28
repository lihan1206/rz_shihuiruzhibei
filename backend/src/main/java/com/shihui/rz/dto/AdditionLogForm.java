package com.shihui.rz.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record AdditionLogForm(
        @NotNull(message = "请选择投加任务")
        Long taskId,
        @NotNull(message = "请输入实际投加量")
        @DecimalMin(value = "0.01", message = "实际投加量必须大于0")
        BigDecimal actualDose,
        @NotNull(message = "请输入实际浓度")
        @DecimalMin(value = "0.01", message = "实际浓度必须大于0")
        BigDecimal actualConcentration,
        @NotNull(message = "请选择开始时间")
        LocalDateTime startTime,
        @NotNull(message = "请选择结束时间")
        LocalDateTime endTime,
        @Size(max = 300, message = "备注不超过300字")
        String notes
) {
}

