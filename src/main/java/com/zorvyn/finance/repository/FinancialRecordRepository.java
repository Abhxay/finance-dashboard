package com.zorvyn.finance.repository;

import com.zorvyn.finance.entity.FinancialRecord;
import com.zorvyn.finance.entity.enums.Category;
import com.zorvyn.finance.entity.enums.RecordType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface FinancialRecordRepository extends JpaRepository<FinancialRecord, Long>, JpaSpecificationExecutor<FinancialRecord> {

    Optional<FinancialRecord> findByIdAndDeletedFalse(Long id);

    Page<FinancialRecord> findAllByDeletedFalse(Pageable pageable);

    @Query("SELECT COALESCE(SUM(r.amount), 0) FROM FinancialRecord r WHERE r.type = :type AND r.deleted = false")
    BigDecimal sumByType(@Param("type") RecordType type);

    @Query("SELECT r.category, COALESCE(SUM(r.amount), 0) FROM FinancialRecord r WHERE r.deleted = false GROUP BY r.category")
    List<Object[]> sumGroupedByCategory();

    @Query("SELECT r FROM FinancialRecord r WHERE r.deleted = false ORDER BY r.createdAt DESC")
    List<FinancialRecord> findRecentActivity(Pageable pageable);

    @Query("""
            SELECT EXTRACT(YEAR FROM r.date), EXTRACT(MONTH FROM r.date),
                   COALESCE(SUM(CASE WHEN r.type = 'INCOME' THEN r.amount ELSE 0 END), 0),
                   COALESCE(SUM(CASE WHEN r.type = 'EXPENSE' THEN r.amount ELSE 0 END), 0)
            FROM FinancialRecord r
            WHERE r.deleted = false
              AND r.date >= :fromDate
            GROUP BY EXTRACT(YEAR FROM r.date), EXTRACT(MONTH FROM r.date)
            ORDER BY EXTRACT(YEAR FROM r.date), EXTRACT(MONTH FROM r.date)
            """)
    List<Object[]> findMonthlyTrend(@Param("fromDate") LocalDate fromDate);

    @Query("""
            SELECT r.category, COALESCE(SUM(r.amount), 0)
            FROM FinancialRecord r
            WHERE r.type = :type AND r.deleted = false
            GROUP BY r.category
            """)
    List<Object[]> sumGroupedByCategoryAndType(@Param("type") RecordType type);
}
