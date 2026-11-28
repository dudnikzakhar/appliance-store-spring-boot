package com.epam.rd.autocode.assessment.appliances.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.math.BigDecimal;
import java.util.Objects;

@Entity
@Table(name = "order_rows")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderRow {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Appliance appliance;

    @NotNull
    @Column(nullable = false)
    private Long number;

    @NotNull
    @DecimalMin("0.00")
    @Column(nullable = false, precision = 19, scale = 2)
    @Builder.Default
    private BigDecimal amount =  BigDecimal.ZERO;

    public void changeQuantity(Long number) {
        this.number = number;
        recalculateAmount();
    }

    @PrePersist
    @PreUpdate
    public void recalculateAmount() {
        if (appliance != null && appliance.getPrice() != null && number != null) {
            this.amount = appliance.getPrice().multiply(BigDecimal.valueOf(number));
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof OrderRow other)) return false;
        return id != null && Objects.equals(id, other.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
