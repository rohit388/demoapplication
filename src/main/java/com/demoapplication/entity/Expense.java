package com.demoapplication.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.Type;
import com.vladmihalcea.hibernate.type.json.JsonType;
import org.hibernate.annotations.TypeDef;
import org.hibernate.type.SqlTypes;


import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;

@Entity
@Table(name = "expenses")
@Data
@TypeDef(name = "jsonb", typeClass = JsonType.class)

public class Expense {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String description;

    private BigDecimal amount;

    private String category;

    private LocalDate date;



    @JdbcTypeCode(SqlTypes.JSON) // explicitly mark as JSON
    @Column(columnDefinition = "jsonb")
    private Map<String, Object> metadata;
}
