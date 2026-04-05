package task.demo.dto.response;

import java.math.BigDecimal;

public interface MonthlySummaryProjection {
    String getMonth(); // format: YYYY-MM
    String getType();
    BigDecimal getTotal();
}
