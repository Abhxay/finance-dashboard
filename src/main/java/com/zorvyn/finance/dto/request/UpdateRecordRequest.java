package com.zorvyn.finance.dto.request;

import com.zorvyn.finance.entity.enums.Category;
import com.zorvyn.finance.entity.enums.RecordType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class UpdateRecordRequest {

    @DecimalMin(value = "0.01", message = "Amount must be greater than zero")
    @Digits(integer = 13, fraction = 2, message = "Invalid amount format")
    private BigDecimal amount;

    private RecordType type;

    private Category category;

    private LocalDate date;

    private String notes;
}
