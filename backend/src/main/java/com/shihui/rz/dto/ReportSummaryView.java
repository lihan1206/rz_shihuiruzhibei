package com.shihui.rz.dto;

import java.util.List;
import java.util.Map;

public record ReportSummaryView(
        Map<String, Long> stats,
        List<Map<String, Object>> prepTrend,
        List<Map<String, Object>> addTrend
) {
}

