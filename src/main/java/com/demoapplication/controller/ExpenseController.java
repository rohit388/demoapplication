package com.demoapplication.controller;

import com.demoapplication.dto.ExpenseRequest;
import com.demoapplication.dto.ExpenseResponse;
import com.demoapplication.service.ExpenseService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.Map;

@RestController
@RequestMapping("/api/expenses")
@Tag(name = "Expense API", description = "Manage expenses, summaries, and categories")
public class ExpenseController {

    private final ExpenseService expenseService;

    public ExpenseController(ExpenseService expenseService) {
        this.expenseService = expenseService;
    }

    @PostMapping
    @Operation(
            summary = "Create a new expense",
            description = "Adds a new expense to the system",
            responses = {
                    @ApiResponse(responseCode = "201", description = "Expense created successfully",
                            content = @Content(schema = @Schema(implementation = ExpenseRequest.class))),
                    @ApiResponse(responseCode = "400", description = "Invalid request data")
            }
    )
    public ResponseEntity<ExpenseRequest> createExpense(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Expense details to create",
                    required = true,
                    content = @Content(schema = @Schema(implementation = ExpenseRequest.class))
            )
            @Valid @RequestBody ExpenseRequest request) {
        ExpenseRequest created = expenseService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping
    @Operation(
            summary = "Get all expenses",
            description = "Fetches expenses with optional filters for date range and category",
            responses = {
                    @ApiResponse(responseCode = "200", description = "List of expenses retrieved successfully")
            }
    )
    public ResponseEntity<Page<ExpenseResponse>> getExpenses(
            @Parameter(description = "Start date filter (yyyy-MM-dd)")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @Parameter(description = "End date filter (yyyy-MM-dd)")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @Parameter(description = "Category filter")
            @RequestParam(required = false) String category,
            @Parameter(description = "Pagination and sorting details")
            @PageableDefault(size = 10, sort = "date", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        Page<ExpenseResponse> expenses = expenseService.getAll(from, to, category, pageable);
        return ResponseEntity.ok(expenses);
    }

    @PutMapping("/{id}")
    @Operation(
            summary = "Update an existing expense",
            description = "Updates the details of an expense by ID",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Expense updated successfully"),
                    @ApiResponse(responseCode = "404", description = "Expense not found")
            }
    )
    public ResponseEntity<ExpenseResponse> updateExpense(
            @Parameter(description = "Expense ID", required = true) @PathVariable Long id,
            @Valid @RequestBody ExpenseRequest request) {
        ExpenseResponse updated = expenseService.update(id, request);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    @Operation(
            summary = "Delete an expense",
            description = "Deletes an expense by ID",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Expense deleted successfully"),
                    @ApiResponse(responseCode = "404", description = "Expense not found")
            }
    )
    public ResponseEntity<String> deleteExpense(
            @Parameter(description = "Expense ID", required = true) @PathVariable Long id) {
        expenseService.delete(id);
        return ResponseEntity.ok("Expense deleted successfully");
    }

    @GetMapping("/summary")
    @Operation(
            summary = "Get expense summary",
            description = "Returns total expense and category-wise breakdown for a date range",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Summary retrieved successfully"),
                    @ApiResponse(responseCode = "400", description = "Invalid date format")
            }
    )
    public ResponseEntity<Map<String, Object>> getSummary(
            @Parameter(description = "Start date (yyyy-MM-dd)", required = true)
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @Parameter(description = "End date (yyyy-MM-dd)", required = true)
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to
    ) {
        Map<String, Object> summary = expenseService.getSummary(from, to);
        return ResponseEntity.ok(summary);
    }
}
