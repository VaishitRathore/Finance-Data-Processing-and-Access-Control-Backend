package task.demo.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import task.demo.entity.FinancialRecord;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface FinancialRecordRepository extends JpaRepository<FinancialRecord, Long>, JpaSpecificationExecutor<FinancialRecord> {
    
    @Query("SELECT COUNT(r) FROM FinancialRecord r")
    long countTotalRecords();

    @Query("SELECT COALESCE(SUM(r.amount), 0) FROM FinancialRecord r WHERE r.type = :type")
    BigDecimal sumAmountByType(@Param("type") task.demo.entity.RecordType type);

    @Query(value = "SELECT category AS category, type AS type, SUM(amount) AS total " +
                   "FROM financial_records GROUP BY category, type ORDER BY total DESC", nativeQuery = true)
    List<task.demo.dto.response.CategorySummaryProjection> getCategoryWiseTotals();

    @Query(value = "SELECT type AS type, TO_CHAR(transaction_date, 'YYYY-MM') AS month, SUM(amount) AS total " +
                   "FROM financial_records GROUP BY type, TO_CHAR(transaction_date, 'YYYY-MM') ORDER BY month DESC", nativeQuery = true)
    List<task.demo.dto.response.MonthlySummaryProjection> getMonthlyTrends();

    List<FinancialRecord> findTop5ByOrderByDateDescCreatedAtDesc();
}
