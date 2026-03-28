package com.shihui.rz.dto;

import java.util.List;
import java.util.Map;

public record DashboardView(
        Map<String, Object> board,
        List<Map<String, Object>> recentPreparation,
        List<Map<String, Object>> recentAddition,
        List<Map<String, Object>> tankSnapshot
) {
}

