package in.co.firstclub.membership_service.service;

import in.co.firstclub.membership_service.dto.request.EligibilityCheckRequest;
import in.co.firstclub.membership_service.dto.request.SubscribeRequest;
import in.co.firstclub.membership_service.dto.request.TierChangeRequest;
import in.co.firstclub.membership_service.dto.response.UserMembershipResponse;
import in.co.firstclub.membership_service.entity.MembershipPlan;
import in.co.firstclub.membership_service.entity.MembershipTier;
import in.co.firstclub.membership_service.entity.UserMembership;
import in.co.firstclub.membership_service.enums.MembershipStatus;
import in.co.firstclub.membership_service.exception.AlreadySubscribedException;
import in.co.firstclub.membership_service.exception.InvalidTierTransitionException;
import in.co.firstclub.membership_service.exception.SubscriptionNotFoundException;
import in.co.firstclub.membership_service.repository.UserMembershipRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.locks.ReentrantLock;

@Service
@RequiredArgsConstructor
public class MembershipSubscriptionService {

    private final UserMembershipRepository membershipRepository;
    private final MembershipPlanService planService;
    private final MembershipTierService tierService;
    private final TierEligibilityService eligibilityService;
    private final TransactionTemplate transactionTemplate;

    // Per-user locks prevent duplicate subscriptions under concurrent requests for the same userId.
    // TransactionTemplate is used so the DB commit happens INSIDE the lock, before it is released —
    // @Transactional alone commits after the method returns (via AOP proxy), which would create a window.
    private final ConcurrentMap<String, ReentrantLock> userLocks = new ConcurrentHashMap<>();

    public UserMembershipResponse subscribe(SubscribeRequest request) {
        ReentrantLock lock = userLocks.computeIfAbsent(request.getUserId(), k -> new ReentrantLock());
        lock.lock();
        try {
            return transactionTemplate.execute(status -> {
                membershipRepository.findByUserIdAndStatus(request.getUserId(), MembershipStatus.ACTIVE)
                    .ifPresent(existing -> { throw new AlreadySubscribedException(request.getUserId()); });

                MembershipPlan plan = planService.getPlanEntityById(request.getPlanId());
                MembershipTier tier = tierService.getTierEntityById(request.getTierId());

                LocalDateTime now = LocalDateTime.now();
                UserMembership membership = UserMembership.builder()
                    .userId(request.getUserId())
                    .plan(plan)
                    .tier(tier)
                    .status(MembershipStatus.ACTIVE)
                    .startDate(now)
                    .endDate(now.plusDays(plan.getDurationInDays()))
                    .autoRenewal(true)
                    .build();

                return toResponse(membershipRepository.save(membership));
            });
        } finally {
            lock.unlock();
        }
    }

    @Transactional
    public UserMembershipResponse upgradeTier(UUID subscriptionId, TierChangeRequest request) {
        UserMembership membership = getActiveMembership(subscriptionId);
        MembershipTier targetTier = tierService.getTierEntityById(request.getTargetTierId());

        if (targetTier.getDisplayOrder() <= membership.getTier().getDisplayOrder()) {
            throw new InvalidTierTransitionException(
                "Upgrade requires a higher tier. Current: " + membership.getTier().getName()
                + ", Target: " + targetTier.getName());
        }

        membership.setTier(targetTier);
        return toResponse(membershipRepository.save(membership));
    }

    @Transactional
    public UserMembershipResponse downgradeTier(UUID subscriptionId, TierChangeRequest request) {
        UserMembership membership = getActiveMembership(subscriptionId);
        MembershipTier targetTier = tierService.getTierEntityById(request.getTargetTierId());

        if (targetTier.getDisplayOrder() >= membership.getTier().getDisplayOrder()) {
            throw new InvalidTierTransitionException(
                "Downgrade requires a lower tier. Current: " + membership.getTier().getName()
                + ", Target: " + targetTier.getName());
        }

        membership.setTier(targetTier);
        return toResponse(membershipRepository.save(membership));
    }

    @Transactional
    public void cancelSubscription(UUID subscriptionId) {
        UserMembership membership = getActiveMembership(subscriptionId);
        membership.setStatus(MembershipStatus.CANCELLED);
        membership.setAutoRenewal(false);
        membershipRepository.save(membership);
    }

    @Transactional(readOnly = true)
    public UserMembershipResponse getUserMembership(String userId) {
        return membershipRepository.findByUserIdAndStatus(userId, MembershipStatus.ACTIVE)
            .map(this::toResponse)
            .orElseThrow(() -> new SubscriptionNotFoundException(userId));
    }

    @Transactional
    public UserMembershipResponse evaluateAndPromoteTier(String userId, EligibilityCheckRequest request) {
        UserMembership membership = membershipRepository
            .findByUserIdAndStatus(userId, MembershipStatus.ACTIVE)
            .orElseThrow(() -> new SubscriptionNotFoundException(userId));

        MembershipTier highestEligible = eligibilityService.findHighestEligibleTier(request)
            .orElse(membership.getTier());

        // Only promote — never auto-demote via this endpoint
        if (highestEligible.getDisplayOrder() > membership.getTier().getDisplayOrder()) {
            membership.setTier(highestEligible);
            return toResponse(membershipRepository.save(membership));
        }

        return toResponse(membership);
    }

    private UserMembership getActiveMembership(UUID subscriptionId) {
        UserMembership membership = membershipRepository.findById(subscriptionId)
            .orElseThrow(() -> new SubscriptionNotFoundException(subscriptionId));
        if (membership.getStatus() != MembershipStatus.ACTIVE) {
            throw new InvalidTierTransitionException(
                "Subscription " + subscriptionId + " is not active (status: " + membership.getStatus() + ")");
        }
        return membership;
    }

    private UserMembershipResponse toResponse(UserMembership m) {
        long daysRemaining = Math.max(0, ChronoUnit.DAYS.between(LocalDateTime.now(), m.getEndDate()));
        return UserMembershipResponse.builder()
            .id(m.getId())
            .userId(m.getUserId())
            .tierId(m.getTier().getId())
            .planName(m.getPlan().getName())
            .tierName(m.getTier().getName())
            .status(m.getStatus())
            .startDate(m.getStartDate())
            .endDate(m.getEndDate())
            .daysRemaining(daysRemaining)
            .autoRenewal(m.isAutoRenewal())
            .build();
    }
}
