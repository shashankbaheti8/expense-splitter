package com.shashank.expense_splitter.entity;

import java.math.BigDecimal;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "expense_splits")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ExpenseSplit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "expense_id", nullable = false, updatable = false)
    private Expense expense;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false, updatable = false)
    private User user;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;

    @Column(name = "share_value", precision = 12, scale = 2)
    private BigDecimal shareValue;

    ExpenseSplit(Expense expense, User user, BigDecimal amount, BigDecimal shareValue) {
        this.expense = expense;
        this.user = user;
        this.amount = amount;
        this.shareValue = shareValue;
    }

    void change(BigDecimal amount, BigDecimal shareValue) {
        this.amount = amount;
        this.shareValue = shareValue;
    }
}
