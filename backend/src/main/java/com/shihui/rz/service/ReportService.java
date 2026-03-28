package com.shihui.rz.service;

import com.shihui.rz.dto.ReportSummaryView;

public interface ReportService {
    ReportSummaryView summary();

    byte[] exportCsv(String type);
}

