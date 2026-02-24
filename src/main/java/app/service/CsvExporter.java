package app.service;

import app.model.ReportEntry;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CsvExporter {

    private static final String HEADER = "timestamp,user,action,inputAddress,matchScore";

    public String export(List<ReportEntry> entries) {
        StringBuilder sb = new StringBuilder();
        sb.append(HEADER).append("\n");

        for (ReportEntry entry : entries) {
            sb.append(escapeCsv(entry.getTimestamp())).append(",");
            sb.append(escapeCsv(entry.getUser())).append(",");
            sb.append(escapeCsv(entry.getAction())).append(",");
            sb.append(escapeCsv(entry.getInputAddress())).append(",");
            sb.append(entry.getMatchScore() != null ? entry.getMatchScore() : "");
            sb.append("\n");
        }

        return sb.toString();
    }

    private String escapeCsv(String value) {
        if (value == null) {
            return "";
        }
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }
}
