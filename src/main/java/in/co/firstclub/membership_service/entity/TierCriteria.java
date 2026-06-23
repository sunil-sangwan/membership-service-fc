package in.co.firstclub.membership_service.entity;

import in.co.firstclub.membership_service.enums.CriteriaType;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;

@Entity
@Table(name = "tier_criteria")
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class TierCriteria extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tier_id", nullable = false)
    private MembershipTier tier;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CriteriaType criteriaType;

    // Numeric threshold for ORDER_COUNT and ORDER_VALUE criteria
    @Column(precision = 12, scale = 2)
    private BigDecimal threshold;

    // Cohort identifier for COHORT_MEMBERSHIP criteria
    private String cohortName;
}
