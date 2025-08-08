package com.demoapplication.service.Impl;

import com.demoapplication.dto.ExpenseRequest;
import com.demoapplication.dto.ExpenseResponse;
import com.demoapplication.entity.Expense;
import com.demoapplication.mapper.ExpenseMapper;
import com.demoapplication.repository.ExpenseRepository;
import com.demoapplication.service.ExpenseService;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import jakarta.persistence.criteria.Predicate;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;


@Service
@Transactional
public class ExpenseServiceImpl implements ExpenseService {

    private final ExpenseRepository expenseRepository;
    private final ExpenseMapper expenseMapper;

    public ExpenseServiceImpl(ExpenseRepository expenseRepository, ExpenseMapper expenseMapper) {
        this.expenseRepository = expenseRepository;
        this.expenseMapper = expenseMapper;
    }

    @Override
    public ExpenseRequest create(ExpenseRequest request) {
        Expense expense = expenseMapper.toEntity(request);
        Expense saved = expenseRepository.save(expense);
        return expenseMapper.toDto(saved);
    }

    @Override
    public Page<ExpenseResponse> getAll(LocalDate from, LocalDate to, String category, Pageable pageable) {
        Specification<Expense> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (from != null && to != null) {
                predicates.add(cb.between(root.get("date"), from, to));
            }

            if (category != null && !category.isEmpty()) {
                predicates.add(cb.equal(cb.lower(root.get("category")), category.toLowerCase()));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };

        Page<Expense> expenses = expenseRepository.findAll(spec, pageable);
        return expenses.map(this::mapToResponse);
    }


    @Override
    public ExpenseResponse update(Long id, ExpenseRequest request) {
        Expense expense = expenseRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Expense not found with ID: " + id));

        expense.setDescription(request.getDescription());
        expense.setAmount(request.getAmount());
        expense.setCategory(request.getCategory());
        expense.setDate(request.getDate());

        Expense updated = expenseRepository.save(expense);
        return mapToResponse(updated);
    }

    @Override
    public void delete(Long id) {
        if (!expenseRepository.existsById(id)) {
            throw new NoSuchElementException("Expense not found with ID: " + id);
        }
        expenseRepository.deleteById(id);
    }

    @Override
    public Map<String, Object> getSummary(LocalDate from, LocalDate to) {
        // Build Specification for date range
        Specification<Expense> spec = (root, query, cb) ->
                cb.between(root.get("date"), from, to);

        // Fetch matching expenses
        List<Expense> expenses = expenseRepository.findAll(spec);

        // Calculate total amount
        BigDecimal total = expenses.stream()
                .map(Expense::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Category-wise breakdown
        Map<String, BigDecimal> breakdown = expenses.stream()
                .collect(Collectors.groupingBy(
                        Expense::getCategory,
                        Collectors.reducing(BigDecimal.ZERO, Expense::getAmount, BigDecimal::add)
                ));

        // Final response
        Map<String, Object> summary = new HashMap<>();
        summary.put("total", total);
        summary.put("breakdown", breakdown);

        return summary;
    }


    private ExpenseResponse mapToResponse(Expense expense) {
        return ExpenseResponse.builder()
                .id(expense.getId())
                .description(expense.getDescription())
                .amount(expense.getAmount())
                .category(expense.getCategory())
                .date(expense.getDate())
                .build();
    }
}

