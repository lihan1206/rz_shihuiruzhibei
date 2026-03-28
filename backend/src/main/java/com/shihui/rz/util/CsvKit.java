package com.shihui.rz.util;

import java.util.List;

public final class CsvKit {

    private CsvKit() {
    }

    public static byte[] build(String[] titles, List<String[]> rows) {
        StringBuilder sb = new StringBuilder();
        appendLine(sb, titles);
        for (String[] row : rows) {
            appendLine(sb, row);
        }
        return ("\uFEFF" + sb).getBytes();
    }

    private static void appendLine(StringBuilder sb, String[] row) {
        for (int i = 0; i < row.length; i++) {
            String cell = row[i] == null ? "" : row[i].replace("\"", "\"\"");
            sb.append("\"").append(cell).append("\"");
            if (i < row.length - 1) {
                sb.append(",");
            }
        }
        sb.append("\n");
    }
}
