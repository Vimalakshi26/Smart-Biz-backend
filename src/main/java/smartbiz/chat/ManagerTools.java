package smartbiz.chat;

import java.time.LocalDate;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import smartbiz.report.dto.ReportDtos.ProfitLoss;
import smartbiz.report.dto.ReportDtos.Receivables;
import smartbiz.report.dto.ReportDtos.SalesSummary;
import smartbiz.report.dto.ReportGroupBy;
import smartbiz.report.service.ReportService;

@Component
public class ManagerTools {

    private final ReportService reports;

    public ManagerTools(ReportService reports) {
        this.reports = reports;
    }

    @Tool(description = "Sales totals and top 5 products between two dates, grouped by month")
    public SalesSummary salesSummary(@ToolParam(description = "YYYY-MM-DD") String fromDate,
                                     @ToolParam(description = "YYYY-MM-DD") String toDate) {
        return reports.getSalesSummary(LocalDate.parse(fromDate), LocalDate.parse(toDate),
                ReportGroupBy.MONTH, 5);
    }

    @Tool(description = "Revenue, expenses and profit between two dates")
    public ProfitLoss profitAndLoss(@ToolParam(description = "YYYY-MM-DD") String fromDate,
                                    @ToolParam(description = "YYYY-MM-DD") String toDate) {
        return reports.getProfitLoss(LocalDate.parse(fromDate), LocalDate.parse(toDate));
    }

    @Tool(description = "Money customers still owe, by customer and age")
    public Receivables receivables() {
        return reports.getReceivables(null, null);
    }
}