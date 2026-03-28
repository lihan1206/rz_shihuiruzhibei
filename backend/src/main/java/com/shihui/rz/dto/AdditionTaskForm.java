package com.shihui.rz.dto;

import com.shihui.rz.enums.TaskStatus;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record AdditionTaskForm(
        @NotBlank(message = "请输入投加点")
        String targetPoint,
        @NotNull(message = "请输入目标浓度")
        @DecimalMin(value = "0.01", message = "目标浓度必须大于0")
        BigDecimal targetConcentration,
        @NotNull(message = "请输入目标投加量")
        @DecimalMin(value = "0.01", message = "目标投加量必须大于0")
        BigDecimal targetDose,
        @NotNull(message = "请选择预计投加时间")
        LocalDateTime expectedTime,
        @NotNull(message = "请选择状态")
        TaskStatus status
) {
}

