package com.shashank.expense_splitter.entity;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.hibernate.annotations.CreationTimestamp;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "expenses")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Expense {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "group_id", nullable = false, updatable = false)
    private Group group;

    @Column(nullable = false)
    private String description;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "paid_by", nullable = false)
    private User paidBy;

    @Enumerated(EnumType.STRING)
    @Column(name = "split_type", nullable = false, length = 20)
    private SplitType splitType;

    @Column(name = "expense_date", nullable = false)
    private LocalDate expenseDate;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "created_by", nullable = false, updatable = false)
    private User createdBy;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @OneToMany(mappedBy = "expense", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id")
    private List<ExpenseSplit> splits = new ArrayList<>();

    public Expense(Group group, User createdBy) {
        this.group = group;
        this.createdBy = createdBy;
    }

    public void update(String description, BigDecimal amount, User paidBy, SplitType splitType,
                       LocalDate expenseDate) {
        this.description = description;
        this.amount = amount;
        this.paidBy = paidBy;
        this.splitType = splitType;
        this.expenseDate = expenseDate;
    }

    public void setSplit(User user, BigDecimal splitAmount, BigDecimal shareValue) {
        splits.stream()
                .filter(s -> s.getUser().getId().equals(user.getId()))
                .findFirst()
                .ifPresentOrElse(s -> s.change(splitAmount, shareValue),
                        () -> splits.add(new ExpenseSplit(this, user, splitAmount, shareValue)));
    }

    public void keepOnlySplitsFor(java.util.Set<Long> userIds) {
        splits.removeIf(s -> !userIds.contains(s.getUser().getId()));
    }
}
