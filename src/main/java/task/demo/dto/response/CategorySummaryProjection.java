package task.demo.dto.response;

import java.math.BigDecimal;

public interface CategorySummaryProjection {
    String getCategory();
    String getType();
    BigDecimal getTotal();
}
