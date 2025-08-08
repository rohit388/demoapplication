package com.demoapplication.mapper;

import com.demoapplication.dto.ExpenseRequest;
import com.demoapplication.entity.Expense;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface  ExpenseMapper extends EntityMapper<ExpenseRequest, Expense>{

    @Override
    Expense toEntity(ExpenseRequest dto);

    @Override
    ExpenseRequest toDto(Expense entity);
}