package com.zorvyn.finance.controller;

import com.zorvyn.finance.dto.response.ApiResponse;
import com.zorvyn.finance.dto.response.DashboardSummaryResponse;
import com.zorvyn.finance.dto.response.MonthlyTrendResponse;
import com.zorvyn.finance.entity.enums.RecordType;
import com.zorvyn.finance.service.DashboardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
@Tag(name = "Dashboard", description = "Aggregated summary and trend analytics")
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping("/summary")
    @PreAuthorize("hasAnyRole('VIEWER', 'ANALYST', 'ADMIN')")
    @Operation(summary = "Get overall financial summary — income, expenses, net balance, recent activity (ALL roles)")
    public ResponseEntity<ApiResponse<DashboardSummaryResponse>> getSummary() {
        return ResponseEntity.ok(ApiResponse.success("Dashboard summary fetched", dashboardService.getSummary()));
    }

    @GetMapping("/trends")
    @PreAuthorize("hasAnyRole('ANALYST', 'ADMIN')")
    @Operation(summary = "Get monthly income vs expense trend (ANALYST, ADMIN)")
    public ResponseEntity<ApiResponse<List<MonthlyTrendResponse>>> getMonthlyTrend(
            @RequestParam(defaultValue = "6") int months
    ) {
        return ResponseEntity.ok(ApiResponse.success("Monthly trend fetched", dashboardService.getMonthlyTrend(months)));
    }

    @GetMapping("/category-breakdown")
    @PreAuthorize("hasAnyRole('ANALYST', 'ADMIN')")
    @Operation(summary = "Get spending/earning totals per category (ANALYST, ADMIN)")
    public ResponseEntity<ApiResponse<Map<String, BigDecimal>>> getCategoryBreakdown(
            @RequestParam(required = false) RecordType type
    ) {
        return ResponseEntity.ok(ApiResponse.success("Category breakdown fetched", dashboardService.getCategoryBreakdown(type)));
    }
}
