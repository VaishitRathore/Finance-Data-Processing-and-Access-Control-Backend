package task.demo.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import task.demo.dto.request.FinancialRecordRequest;
import task.demo.dto.response.FinancialRecordResponse;
import task.demo.dto.response.PagedResponse;
import task.demo.entity.FinancialRecord;
import task.demo.entity.RecordType;
import task.demo.entity.User;
import task.demo.exception.ResourceNotFoundException;
import task.demo.repository.FinancialRecordRepository;
import task.demo.repository.FinancialRecordSpecification;
import task.demo.repository.UserRepository;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class FinancialRecordService {

    private final FinancialRecordRepository recordRepository;
    private final UserRepository userRepository;

    @Transactional
    public FinancialRecordResponse createRecord(FinancialRecordRequest request, String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        FinancialRecord record = FinancialRecord.builder()
                .amount(request.getAmount())
                .type(request.getType())
                .category(request.getCategory())
                .date(request.getDate())
                .notes(request.getNotes())
                .createdBy(user)
                .build();

        FinancialRecord saved = recordRepository.save(record);
        return FinancialRecordResponse.fromEntity(saved);
    }

    @Transactional
    public FinancialRecordResponse updateRecord(Long id, FinancialRecordRequest request) {
        FinancialRecord record = recordRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Record not found with id: " + id));

        record.setAmount(request.getAmount());
        record.setType(request.getType());
        record.setCategory(request.getCategory());
        record.setDate(request.getDate());
        record.setNotes(request.getNotes());

        FinancialRecord updated = recordRepository.save(record);
        return FinancialRecordResponse.fromEntity(updated);
    }

    @Transactional
    public void deleteRecord(Long id) {
        if (!recordRepository.existsById(id)) {
            throw new ResourceNotFoundException("Record not found with id: " + id);
        }
        recordRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public PagedResponse<FinancialRecordResponse> getRecords(
            LocalDate startDate, LocalDate endDate, String category, RecordType type, Pageable pageable) {

        Specification<FinancialRecord> spec = FinancialRecordSpecification.filterBy(startDate, endDate, category, type);
        Page<FinancialRecord> recordsPage = recordRepository.findAll(spec, pageable);
        
        Page<FinancialRecordResponse> responsePage = recordsPage.map(FinancialRecordResponse::fromEntity);
        return PagedResponse.of(responsePage);
    }

    @Transactional(readOnly = true)
    public FinancialRecordResponse getRecordById(Long id) {
        return recordRepository.findById(id)
                .map(FinancialRecordResponse::fromEntity)
                .orElseThrow(() -> new ResourceNotFoundException("Record not found with id: " + id));
    }
}
