package com.shihui.rz.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record MaterialForm(
        @NotBlank(message = "请输入批次号")
        String batchNo,
        @NotBlank(message = "请输入原料名称")
        String materialName,
        @NotNull(message = "请输入入库量")
        @DecimalMin(value = "0.01", message = "入库量必须大于0")
        BigDecimal quantity,
        @NotBlank(message = "请输入单位")
        String unit,
        @NotBlank(message = "请输入存放位置")
        String storageLocation
) {
}

