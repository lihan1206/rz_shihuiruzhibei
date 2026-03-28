package com.shihui.rz.dto;

import com.shihui.rz.enums.TaskStatus;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PreparationTaskForm(
        @NotBlank(message = "请输入任务名称")
        String taskName,
        @NotNull(message = "请输入目标浓度")
        @DecimalMin(value = "0.01", message = "目标浓度必须大于0")
        BigDecimal targetConcentration,
        @NotNull(message = "请输入目标体积")
        @DecimalMin(value = "0.01", message = "目标体积必须大于0")
        BigDecimal targetVolume,
        @NotNull(message = "请选择预计开始时间")
        LocalDateTime expectedStartTime,
        @NotNull(message = "请选择预计结束时间")
        LocalDateTime expectedEndTime,
        @NotNull(message = "请选择状态")
        TaskStatus status
) {
}

