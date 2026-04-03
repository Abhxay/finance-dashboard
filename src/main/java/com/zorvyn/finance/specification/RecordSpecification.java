package com.zorvyn.finance.specification;

import com.zorvyn.finance.entity.FinancialRecord;
import com.zorvyn.finance.entity.enums.Category;
import com.zorvyn.finance.entity.enums.RecordType;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class RecordSpecification {

    public static Specification<FinancialRecord> filter(
            RecordType type,
            Category category,
            LocalDate startDate,
            LocalDate endDate
    ) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            predicates.add(cb.equal(root.get("deleted"), false));

            if (type != null) {
                predicates.add(cb.equal(root.get("type"), type));
            }

            if (category != null) {
                predicates.add(cb.equal(root.get("category"), category));
            }

            if (startDate != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("date"), startDate));
            }

            if (endDate != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("date"), endDate));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
