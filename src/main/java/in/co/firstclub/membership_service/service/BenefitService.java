package in.co.firstclub.membership_service.service;

import in.co.firstclub.membership_service.dto.response.BenefitResponse;
import in.co.firstclub.membership_service.dto.response.BenefitsCheckResponse;
import in.co.firstclub.membership_service.dto.response.UserMembershipResponse;
import in.co.firstclub.membership_service.enums.BenefitType;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BenefitService {

    private final MembershipSubscriptionService subscriptionService;
    private final MembershipTierService tierService;

    public BenefitsCheckResponse getUserActiveBenefits(String userId) {
        UserMembershipResponse membership = subscriptionService.getUserMembership(userId);
        List<BenefitResponse> benefits = tierService.getTierBenefits(membership.getTierId());

        boolean hasFreeDelivery = benefits.stream()
            .anyMatch(b -> b.getBenefitType() == BenefitType.FREE_DELIVERY);

        BigDecimal discountPercent = benefits.stream()
            .filter(b -> b.getBenefitType() == BenefitType.DISCOUNT_PERCENT)
            .map(b -> new BigDecimal(b.getBenefitValue()))
            .reduce(BigDecimal.ZERO, BigDecimal::max);

        boolean hasEarlyAccess = benefits.stream()
            .anyMatch(b -> b.getBenefitType() == BenefitType.EARLY_ACCESS);

        boolean hasPrioritySupport = benefits.stream()
            .anyMatch(b -> b.getBenefitType() == BenefitType.PRIORITY_SUPPORT);

        List<String> coupons = benefits.stream()
            .filter(b -> b.getBenefitType() == BenefitType.EXCLUSIVE_COUPON)
            .map(BenefitResponse::getBenefitValue)
            .collect(Collectors.toList());

        return BenefitsCheckResponse.builder()
            .userId(userId)
            .tierName(membership.getTierName().name())
            .hasFreeDelivery(hasFreeDelivery)
            .discountPercent(discountPercent)
            .hasEarlyAccess(hasEarlyAccess)
            .hasPrioritySupport(hasPrioritySupport)
            .exclusiveCoupons(coupons)
            .benefits(benefits)
            .build();
    }
}
