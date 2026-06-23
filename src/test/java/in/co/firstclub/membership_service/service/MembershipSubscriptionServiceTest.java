package in.co.firstclub.membership_service.service;

import in.co.firstclub.membership_service.dto.request.SubscribeRequest;
import in.co.firstclub.membership_service.dto.request.TierChangeRequest;
import in.co.firstclub.membership_service.dto.response.UserMembershipResponse;
import in.co.firstclub.membership_service.entity.MembershipPlan;
import in.co.firstclub.membership_service.entity.MembershipTier;
import in.co.firstclub.membership_service.entity.UserMembership;
import in.co.firstclub.membership_service.enums.MembershipStatus;
import in.co.firstclub.membership_service.enums.PlanType;
import in.co.firstclub.membership_service.enums.TierName;
import in.co.firstclub.membership_service.exception.AlreadySubscribedException;
import in.co.firstclub.membership_service.exception.InvalidTierTransitionException;
import in.co.firstclub.membership_service.repository.UserMembershipRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.transaction.support.SimpleTransactionStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class MembershipSubscriptionServiceTest {

    private UserMembershipRepository membershipRepository;
    private MembershipPlanService planService;
    private MembershipTierService tierService;
    private TierEligibilityService eligibilityService;
    private MembershipSubscriptionService service;

    /** Synchronous no-op transaction template — executes callback immediately, no real DB transaction. */
    private static TransactionTemplate noOpTx() {
        TransactionTemplate tx = mock(TransactionTemplate.class);
        when(tx.execute(any())).thenAnswer(inv -> {
            org.springframework.transaction.support.TransactionCallback<?> cb = inv.getArgument(0);
            return cb.doInTransaction(new SimpleTransactionStatus());
        });
        return tx;
    }

    private MembershipPlan monthlyPlan;
    private MembershipTier silverTier;
    private MembershipTier goldTier;

    @BeforeEach
    void setUp() {
        membershipRepository = mock(UserMembershipRepository.class);
        planService = mock(MembershipPlanService.class);
        tierService = mock(MembershipTierService.class);
        eligibilityService = mock(TierEligibilityService.class);
        service = new MembershipSubscriptionService(membershipRepository, planService, tierService, eligibilityService, noOpTx());

        monthlyPlan = MembershipPlan.builder()
            .id(UUID.randomUUID()).name(PlanType.MONTHLY)
            .price(new BigDecimal("99.00")).durationInDays(30).active(true).build();

        silverTier = MembershipTier.builder()
            .id(UUID.randomUUID()).name(TierName.SILVER).displayOrder(1).active(true).build();
        silverTier.setBenefits(java.util.List.of());
        silverTier.setCriteria(java.util.List.of());

        goldTier = MembershipTier.builder()
            .id(UUID.randomUUID()).name(TierName.GOLD).displayOrder(2).active(true).build();
        goldTier.setBenefits(java.util.List.of());
        goldTier.setCriteria(java.util.List.of());
    }

    @Test
    void shouldSubscribeSuccessfully() {
        when(membershipRepository.findByUserIdAndStatusWithLock(any(), any())).thenReturn(Optional.empty());
        when(planService.getPlanEntityById(monthlyPlan.getId())).thenReturn(monthlyPlan);
        when(tierService.getTierEntityById(silverTier.getId())).thenReturn(silverTier);

        UserMembership saved = buildActiveMembership(silverTier);
        when(membershipRepository.save(any())).thenReturn(saved);

        SubscribeRequest req = new SubscribeRequest();
        req.setUserId("user-1");
        req.setPlanId(monthlyPlan.getId());
        req.setTierId(silverTier.getId());

        UserMembershipResponse response = service.subscribe(req);
        assertThat(response.getStatus()).isEqualTo(MembershipStatus.ACTIVE);
        assertThat(response.getTierName()).isEqualTo(TierName.SILVER);
    }

    @Test
    void shouldThrowWhenAlreadySubscribed() {
        UserMembership existing = buildActiveMembership(silverTier);
        when(membershipRepository.findByUserIdAndStatus("user-1", MembershipStatus.ACTIVE))
            .thenReturn(Optional.of(existing));

        SubscribeRequest req = new SubscribeRequest();
        req.setUserId("user-1");
        req.setPlanId(monthlyPlan.getId());
        req.setTierId(silverTier.getId());

        assertThatThrownBy(() -> service.subscribe(req))
            .isInstanceOf(AlreadySubscribedException.class);
    }

    @Test
    void shouldUpgradeTierSuccessfully() {
        UserMembership membership = buildActiveMembership(silverTier);
        when(membershipRepository.findById(membership.getId())).thenReturn(Optional.of(membership));
        when(tierService.getTierEntityById(goldTier.getId())).thenReturn(goldTier);
        when(membershipRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        TierChangeRequest req = new TierChangeRequest();
        req.setTargetTierId(goldTier.getId());

        UserMembershipResponse response = service.upgradeTier(membership.getId(), req);
        assertThat(response.getTierName()).isEqualTo(TierName.GOLD);
    }

    @Test
    void shouldRejectDowngradeWhenTargetIsHigher() {
        UserMembership membership = buildActiveMembership(goldTier);
        when(membershipRepository.findById(membership.getId())).thenReturn(Optional.of(membership));
        when(tierService.getTierEntityById(silverTier.getId())).thenReturn(silverTier);

        TierChangeRequest req = new TierChangeRequest();
        req.setTargetTierId(silverTier.getId());

        // Calling upgrade with a lower tier should fail
        assertThatThrownBy(() -> service.upgradeTier(membership.getId(), req))
            .isInstanceOf(InvalidTierTransitionException.class);
    }

    @Test
    void shouldCancelSubscription() {
        UserMembership membership = buildActiveMembership(silverTier);
        when(membershipRepository.findById(membership.getId())).thenReturn(Optional.of(membership));
        when(membershipRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        service.cancelSubscription(membership.getId());

        verify(membershipRepository).save(argThat(m -> m.getStatus() == MembershipStatus.CANCELLED));
    }

    private UserMembership buildActiveMembership(MembershipTier tier) {
        return UserMembership.builder()
            .id(UUID.randomUUID()).userId("user-1")
            .plan(monthlyPlan).tier(tier)
            .status(MembershipStatus.ACTIVE)
            .startDate(LocalDateTime.now())
            .endDate(LocalDateTime.now().plusDays(30))
            .autoRenewal(true).version(0L).build();
    }
}
