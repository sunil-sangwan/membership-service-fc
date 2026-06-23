package in.co.firstclub.membership_service.entity;

import in.co.firstclub.membership_service.enums.BenefitCriteriaType;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;

@Entity
@Table(name = "benefit_criteria")
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class BenefitCriteria extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "benefit_id", nullable = false)
    private TierBenefit benefit;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private BenefitCriteriaType criteriaType;

    // Minimum cart value for MIN_ORDER_VALUE type
    @Column(precision = 12, scale = 2)
    private BigDecimal threshold;

    // Grocery category slug for PRODUCT_CATEGORY type (e.g., "DAIRY_EGGS", "ORGANIC")
    private String categoryName;
}
