package task.demo.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import task.demo.dto.response.DashboardSummaryResponse;
import task.demo.dto.response.FinancialRecordResponse;
import task.demo.entity.RecordType;
import task.demo.repository.FinancialRecordRepository;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final FinancialRecordRepository recordRepository;

    @Transactional(readOnly = true)
    public DashboardSummaryResponse getSummary() {
        
        long totalRecords = recordRepository.countTotalRecords();
        BigDecimal totalIncome = recordRepository.sumAmountByType(RecordType.INCOME);
        BigDecimal totalExpense = recordRepository.sumAmountByType(RecordType.EXPENSE);
        
        // Net Balance = Income + Investment - Expense (or however business logic defines it)
        BigDecimal totalInvestment = recordRepository.sumAmountByType(RecordType.INVESTMENT);
        BigDecimal netBalance = totalIncome.add(totalInvestment).subtract(totalExpense);

        var categorySummaries = recordRepository.getCategoryWiseTotals();
        var monthlyTrends = recordRepository.getMonthlyTrends();

        List<FinancialRecordResponse> recentTransactions = recordRepository.findTop5ByOrderByDateDescCreatedAtDesc()
                .stream()
                .map(FinancialRecordResponse::fromEntity)
                .collect(Collectors.toList());

        return DashboardSummaryResponse.builder()
                .totalRecords(totalRecords)
                .totalIncome(totalIncome)
                .totalExpense(totalExpense)
                .netBalance(netBalance)
                .categorySummaries(categorySummaries)
                .monthlyTrends(monthlyTrends)
                .recentTransactions(recentTransactions)
                .build();
    }
}
