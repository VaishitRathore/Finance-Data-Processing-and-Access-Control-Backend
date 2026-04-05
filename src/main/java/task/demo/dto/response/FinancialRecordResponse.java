package task.demo.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import task.demo.entity.FinancialRecord;
import task.demo.entity.RecordType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FinancialRecordResponse {
    private Long id;
    private RecordType type;
    private String category;
    private BigDecimal amount;
    private String currency;
    private String notes;
    private LocalDate date;
    private String createdByEmail;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static FinancialRecordResponse fromEntity(FinancialRecord record) {
        return FinancialRecordResponse.builder()
                .id(record.getId())
                .type(record.getType())
                .category(record.getCategory())
                .amount(record.getAmount())
                .currency(record.getCurrency())
                .notes(record.getNotes())
                .date(record.getDate())
                .createdByEmail(record.getCreatedBy() != null ? record.getCreatedBy().getEmail() : null)
                .createdAt(record.getCreatedAt())
                .updatedAt(record.getUpdatedAt())
                .build();
    }
}
