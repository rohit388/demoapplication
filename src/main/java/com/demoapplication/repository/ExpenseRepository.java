package com.demoapplication.repository;


import com.demoapplication.entity.Expense;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;

//@Repository
//public interface ExpenseRepository extends JpaRepository<Expense,Long>{
//    Page<Expense> findAll(Specification<Expense> spec, Pageable pageable);
//    // No custom methods needed for now – JpaSpecificationExecutor will help with dynamic filtering
//}



public interface ExpenseRepository extends JpaRepository<Expense, Long>, JpaSpecificationExecutor<Expense> {

}
