package in.co.firstclub.membership_service.entity;

import in.co.firstclub.membership_service.enums.BenefitType;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "tier_benefits")
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class TierBenefit extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tier_id", nullable = false)
    private MembershipTier tier;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private BenefitType benefitType;

    // Flexible value: "10" for 10% discount, "true" for free delivery, coupon code for EXCLUSIVE_COUPON
    @Column(nullable = false)
    private String benefitValue;

    private String description;

    @OneToMany(mappedBy = "benefit", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Builder.Default
    private List<BenefitCriteria> criteria = new ArrayList<>();
}
