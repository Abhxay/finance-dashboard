package com.zorvyn.finance.service;

import com.zorvyn.finance.dto.response.DashboardSummaryResponse;
import com.zorvyn.finance.dto.response.MonthlyTrendResponse;
import com.zorvyn.finance.dto.response.RecordResponse;
import com.zorvyn.finance.entity.enums.RecordType;
import com.zorvyn.finance.repository.FinancialRecordRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.Month;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final FinancialRecordRepository recordRepository;

    public DashboardSummaryResponse getSummary() {
        BigDecimal totalIncome = recordRepository.sumByType(RecordType.INCOME);
        BigDecimal totalExpenses = recordRepository.sumByType(RecordType.EXPENSE);
        BigDecimal netBalance = totalIncome.subtract(totalExpenses);

        Map<String, BigDecimal> categoryBreakdown = new LinkedHashMap<>();
        recordRepository.sumGroupedByCategory().forEach(row ->
                categoryBreakdown.put(row[0].toString(), (BigDecimal) row[1])
        );

        List<RecordResponse> recentActivity = recordRepository
                .findRecentActivity(PageRequest.of(0, 5))
                .stream()
                .map(RecordResponse::from)
                .collect(Collectors.toList());

        return DashboardSummaryResponse.builder()
                .totalIncome(totalIncome)
                .totalExpenses(totalExpenses)
                .netBalance(netBalance)
                .categoryBreakdown(categoryBreakdown)
                .recentActivity(recentActivity)
                .build();
    }

    public List<MonthlyTrendResponse> getMonthlyTrend(int months) {
        LocalDate fromDate = LocalDate.now().minusMonths(months).withDayOfMonth(1);

        return recordRepository.findMonthlyTrend(fromDate).stream().map(row -> {
            int year = ((Number) row[0]).intValue();
            int month = ((Number) row[1]).intValue();
            BigDecimal income = (BigDecimal) row[2];
            BigDecimal expense = (BigDecimal) row[3];

            return new MonthlyTrendResponse(
                    year,
                    month,
                    Month.of(month).name(),
                    income,
                    expense,
                    income.subtract(expense)
            );
        }).collect(Collectors.toList());
    }

    public Map<String, BigDecimal> getCategoryBreakdown(RecordType type) {
        List<Object[]> rows = type != null
                ? recordRepository.sumGroupedByCategoryAndType(type)
                : recordRepository.sumGroupedByCategory();

        Map<String, BigDecimal> result = new LinkedHashMap<>();
        rows.forEach(row -> result.put(row[0].toString(), (BigDecimal) row[1]));
        return result;
    }
}
