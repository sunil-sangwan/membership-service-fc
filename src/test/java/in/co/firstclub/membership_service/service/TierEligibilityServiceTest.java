package in.co.firstclub.membership_service.service;

import in.co.firstclub.membership_service.dto.request.EligibilityCheckRequest;
import in.co.firstclub.membership_service.entity.MembershipTier;
import in.co.firstclub.membership_service.entity.TierCriteria;
import in.co.firstclub.membership_service.enums.CriteriaType;
import in.co.firstclub.membership_service.enums.TierName;
import in.co.firstclub.membership_service.repository.MembershipTierRepository;
import in.co.firstclub.membership_service.service.strategy.CohortStrategy;
import in.co.firstclub.membership_service.service.strategy.OrderCountStrategy;
import in.co.firstclub.membership_service.service.strategy.OrderValueStrategy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class TierEligibilityServiceTest {

    private MembershipTierRepository tierRepository;
    private TierEligibilityService service;

    @BeforeEach
    void setUp() {
        tierRepository = mock(MembershipTierRepository.class);
        service = new TierEligibilityService(tierRepository,
            List.of(new OrderCountStrategy(), new OrderValueStrategy(), new CohortStrategy()));
    }

    @Test
    void shouldReturnSilverForNewUser() {
        MembershipTier silver = buildTier(TierName.SILVER, 1, List.of(
            buildCriteria(CriteriaType.ORDER_COUNT, BigDecimal.ZERO, null)));

        when(tierRepository.findAllByActiveTrueOrderByDisplayOrderAsc()).thenReturn(List.of(silver));

        EligibilityCheckRequest req = new EligibilityCheckRequest();
        req.setOrderCount(0);

        Optional<MembershipTier> result = service.findHighestEligibleTier(req);
        assertThat(result).isPresent().get().extracting(MembershipTier::getName).isEqualTo(TierName.SILVER);
    }

    @Test
    void shouldReturnGoldWhenOrderCountExceedsThreshold() {
        MembershipTier silver = buildTier(TierName.SILVER, 1, List.of(
            buildCriteria(CriteriaType.ORDER_COUNT, BigDecimal.ZERO, null)));
        MembershipTier gold = buildTier(TierName.GOLD, 2, List.of(
            buildCriteria(CriteriaType.ORDER_COUNT, new BigDecimal("5"), null)));

        when(tierRepository.findAllByActiveTrueOrderByDisplayOrderAsc()).thenReturn(List.of(silver, gold));

        EligibilityCheckRequest req = new EligibilityCheckRequest();
        req.setOrderCount(6);

        Optional<MembershipTier> result = service.findHighestEligibleTier(req);
        assertThat(result).isPresent().get().extracting(MembershipTier::getName).isEqualTo(TierName.GOLD);
    }

    @Test
    void shouldReturnGoldWhenOrderValueExceedsThreshold() {
        MembershipTier silver = buildTier(TierName.SILVER, 1, List.of(
            buildCriteria(CriteriaType.ORDER_COUNT, BigDecimal.ZERO, null)));
        MembershipTier gold = buildTier(TierName.GOLD, 2, List.of(
            buildCriteria(CriteriaType.ORDER_VALUE, new BigDecimal("5000"), null)));

        when(tierRepository.findAllByActiveTrueOrderByDisplayOrderAsc()).thenReturn(List.of(silver, gold));

        EligibilityCheckRequest req = new EligibilityCheckRequest();
        req.setOrderCount(1);
        req.setTotalOrderValue(new BigDecimal("6000"));

        Optional<MembershipTier> result = service.findHighestEligibleTier(req);
        assertThat(result).isPresent().get().extracting(MembershipTier::getName).isEqualTo(TierName.GOLD);
    }

    @Test
    void shouldReturnPlatinumForVipCohort() {
        MembershipTier silver = buildTier(TierName.SILVER, 1, List.of(
            buildCriteria(CriteriaType.ORDER_COUNT, BigDecimal.ZERO, null)));
        MembershipTier platinum = buildTier(TierName.PLATINUM, 3, List.of(
            buildCriteria(CriteriaType.COHORT_MEMBERSHIP, null, "VIP")));

        when(tierRepository.findAllByActiveTrueOrderByDisplayOrderAsc()).thenReturn(List.of(silver, platinum));

        EligibilityCheckRequest req = new EligibilityCheckRequest();
        req.setOrderCount(0);
        req.setCohortNames(List.of("VIP", "BETA"));

        Optional<MembershipTier> result = service.findHighestEligibleTier(req);
        assertThat(result).isPresent().get().extracting(MembershipTier::getName).isEqualTo(TierName.PLATINUM);
    }

    @Test
    void shouldNotUpgradeToGoldWhenBelowThresholds() {
        MembershipTier silver = buildTier(TierName.SILVER, 1, List.of(
            buildCriteria(CriteriaType.ORDER_COUNT, BigDecimal.ZERO, null)));
        MembershipTier gold = buildTier(TierName.GOLD, 2, List.of(
            buildCriteria(CriteriaType.ORDER_COUNT, new BigDecimal("5"), null),
            buildCriteria(CriteriaType.ORDER_VALUE, new BigDecimal("5000"), null)));

        when(tierRepository.findAllByActiveTrueOrderByDisplayOrderAsc()).thenReturn(List.of(silver, gold));

        EligibilityCheckRequest req = new EligibilityCheckRequest();
        req.setOrderCount(2);
        req.setTotalOrderValue(new BigDecimal("1000"));

        Optional<MembershipTier> result = service.findHighestEligibleTier(req);
        assertThat(result).isPresent().get().extracting(MembershipTier::getName).isEqualTo(TierName.SILVER);
    }

    private MembershipTier buildTier(TierName name, int displayOrder, List<TierCriteria> criteria) {
        MembershipTier tier = MembershipTier.builder()
            .name(name).displayOrder(displayOrder).active(true).build();
        criteria.forEach(c -> c.setTier(tier));
        tier.setCriteria(criteria);
        tier.setBenefits(List.of());
        return tier;
    }

    private TierCriteria buildCriteria(CriteriaType type, BigDecimal threshold, String cohort) {
        return TierCriteria.builder()
            .criteriaType(type).threshold(threshold).cohortName(cohort).build();
    }
}
