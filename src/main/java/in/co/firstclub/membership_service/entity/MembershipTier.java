package in.co.firstclub.membership_service.entity;

import in.co.firstclub.membership_service.enums.TierName;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "membership_tiers")
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class MembershipTier extends BaseEntity {

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, unique = true)
    private TierName name;

    // Lower = lower tier (SILVER=1, GOLD=2, PLATINUM=3)
    @Column(nullable = false)
    private int displayOrder;

    private String description;

    @Column(nullable = false)
    private boolean active;

    @OneToMany(mappedBy = "tier", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Builder.Default
    private List<TierBenefit> benefits = new ArrayList<>();

    @OneToMany(mappedBy = "tier", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Builder.Default
    private List<TierCriteria> criteria = new ArrayList<>();
}
