package com.shihui.rz.dto;

import com.shihui.rz.enums.TankStatus;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record TankForm(
        @NotBlank(message = "请输入储罐名称")
        String tankName,
        @NotNull(message = "请输入液位")
        @DecimalMin(value = "0.00", message = "液位不能小于0")
        @DecimalMax(value = "100.00", message = "液位不能大于100")
        BigDecimal currentLevel,
        @NotNull(message = "请输入温度")
        BigDecimal temperature,
        @NotNull(message = "请选择状态")
        TankStatus status
) {
}

