package com.demoapplication.service;

import com.demoapplication.dto.ExpenseRequest;
import com.demoapplication.dto.ExpenseResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.Map;


public interface ExpenseService {
    ExpenseRequest create(ExpenseRequest request);

    Page<ExpenseResponse> getAll(LocalDate from, LocalDate to, String category, Pageable pageable);

    ExpenseResponse update(Long id, ExpenseRequest request);

    void delete(Long id);

    Map<String, Object> getSummary(LocalDate from, LocalDate to);
}