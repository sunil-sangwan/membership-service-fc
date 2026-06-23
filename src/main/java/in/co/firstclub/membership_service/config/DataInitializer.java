package in.co.firstclub.membership_service.config;

import in.co.firstclub.membership_service.entity.BenefitCriteria;
import in.co.firstclub.membership_service.entity.MembershipPlan;
import in.co.firstclub.membership_service.entity.MembershipTier;
import in.co.firstclub.membership_service.entity.TierBenefit;
import in.co.firstclub.membership_service.entity.TierCriteria;
import in.co.firstclub.membership_service.enums.*;
import in.co.firstclub.membership_service.repository.BenefitCriteriaRepository;
import in.co.firstclub.membership_service.repository.MembershipPlanRepository;
import in.co.firstclub.membership_service.repository.MembershipTierRepository;
import in.co.firstclub.membership_service.repository.TierBenefitRepository;
import in.co.firstclub.membership_service.repository.TierCriteriaRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final MembershipPlanRepository planRepository;
    private final MembershipTierRepository tierRepository;
    private final TierBenefitRepository benefitRepository;
    private final TierCriteriaRepository criteriaRepository;
    private final BenefitCriteriaRepository benefitCriteriaRepository;

    @Override
    @Transactional
    public void run(String... args) {
        seedPlans();
        seedTiers();
        log.info("FirstClub membership data seeded successfully.");
    }

    // ---------------------------------------------------------------------------
    // Plans — grocery subscription pricing
    // ---------------------------------------------------------------------------

    private void seedPlans() {
        planRepository.save(MembershipPlan.builder()
            .name(PlanType.MONTHLY).price(new BigDecimal("149.00")).durationInDays(30)
            .description("Monthly — try FirstClub, cancel anytime").active(true).build());

        planRepository.save(MembershipPlan.builder()
            .name(PlanType.QUARTERLY).price(new BigDecimal("399.00")).durationInDays(90)
            .description("Quarterly — save 11% vs monthly").active(true).build());

        planRepository.save(MembershipPlan.builder()
            .name(PlanType.YEARLY).price(new BigDecimal("1199.00")).durationInDays(365)
            .description("Yearly — save 33% vs monthly, best value").active(true).build());
    }

    // ---------------------------------------------------------------------------
    // Tiers
    // ---------------------------------------------------------------------------

    private void seedTiers() {
        MembershipTier silver = seedSilverTier();
        MembershipTier gold = seedGoldTier();
        MembershipTier platinum = seedPlatinumTier();
        log.info("Seeded tiers: {}, {}, {}", silver.getName(), gold.getName(), platinum.getName());
    }

    // ---------------------------------------------------------------------------
    // SILVER — base tier, free delivery on orders ≥ ₹499
    // Tier criteria: at least 1 order placed
    // ---------------------------------------------------------------------------
    private MembershipTier seedSilverTier() {
        MembershipTier tier = tierRepository.save(MembershipTier.builder()
            .name(TierName.SILVER).displayOrder(1)
            .description("Start fresh — clean groceries delivered to your door")
            .active(true).build());

        TierBenefit freeDelivery = benefitRepository.save(TierBenefit.builder()
            .tier(tier).benefitType(BenefitType.FREE_DELIVERY).benefitValue("true")
            .description("Free delivery on orders above ₹499").build());
        benefitCriteriaRepository.save(BenefitCriteria.builder()
            .benefit(freeDelivery).criteriaType(BenefitCriteriaType.MIN_ORDER_VALUE)
            .threshold(new BigDecimal("499")).build());

        criteriaRepository.save(TierCriteria.builder()
            .tier(tier).criteriaType(CriteriaType.ORDER_COUNT)
            .threshold(BigDecimal.ONE).build());

        return tier;
    }

    // ---------------------------------------------------------------------------
    // GOLD — weekly shopper (≥4 orders/month or ≥₹2500/month)
    // Discounts on DAIRY_EGGS, ORGANIC, FRESH_PRODUCE
    // Coupon valid on orders ≥ ₹299
    // ---------------------------------------------------------------------------
    private MembershipTier seedGoldTier() {
        MembershipTier tier = tierRepository.save(MembershipTier.builder()
            .name(TierName.GOLD).displayOrder(2)
            .description("Your weekly staples, sorted — shop smarter every time")
            .active(true).build());

        // Free delivery on orders ≥ ₹299
        TierBenefit freeDelivery = benefitRepository.save(TierBenefit.builder()
            .tier(tier).benefitType(BenefitType.FREE_DELIVERY).benefitValue("true")
            .description("Free delivery on orders above ₹299").build());
        benefitCriteriaRepository.save(BenefitCriteria.builder()
            .benefit(freeDelivery).criteriaType(BenefitCriteriaType.MIN_ORDER_VALUE)
            .threshold(new BigDecimal("299")).build());

        // 5% discount — DAIRY_EGGS, ORGANIC, FRESH_PRODUCE only
        TierBenefit discount = benefitRepository.save(TierBenefit.builder()
            .tier(tier).benefitType(BenefitType.DISCOUNT_PERCENT).benefitValue("5")
            .description("Extra 5% off on dairy & eggs, organic, and fresh produce").build());
        for (String category : new String[]{"DAIRY_EGGS", "ORGANIC", "FRESH_PRODUCE"}) {
            benefitCriteriaRepository.save(BenefitCriteria.builder()
                .benefit(discount).criteriaType(BenefitCriteriaType.PRODUCT_CATEGORY)
                .categoryName(category).build());
        }

        // ₹50 off coupon on any order ≥ ₹299
        TierBenefit coupon = benefitRepository.save(TierBenefit.builder()
            .tier(tier).benefitType(BenefitType.EXCLUSIVE_COUPON).benefitValue("FC5FRESH")
            .description("₹50 off on your next order above ₹299").build());
        benefitCriteriaRepository.save(BenefitCriteria.builder()
            .benefit(coupon).criteriaType(BenefitCriteriaType.MIN_ORDER_VALUE)
            .threshold(new BigDecimal("299")).build());

        criteriaRepository.save(TierCriteria.builder()
            .tier(tier).criteriaType(CriteriaType.ORDER_COUNT)
            .threshold(new BigDecimal("4")).build());
        criteriaRepository.save(TierCriteria.builder()
            .tier(tier).criteriaType(CriteriaType.ORDER_VALUE)
            .threshold(new BigDecimal("2500")).build());

        return tier;
    }

    // ---------------------------------------------------------------------------
    // PLATINUM — committed clean eater (≥8 orders/month, ≥₹5000/month, or FOUNDING_MEMBER cohort)
    // Free delivery on all orders (no minimum), 10% off 5 categories,
    // early access, priority support, two exclusive coupons
    // ---------------------------------------------------------------------------
    private MembershipTier seedPlatinumTier() {
        MembershipTier tier = tierRepository.save(MembershipTier.builder()
            .name(TierName.PLATINUM).displayOrder(3)
            .description("Full commitment to clean eating — our most trusted members")
            .active(true).build());

        // Free delivery — no minimum, applies to ALL orders
        benefitRepository.save(TierBenefit.builder()
            .tier(tier).benefitType(BenefitType.FREE_DELIVERY).benefitValue("true")
            .description("Free delivery on every order — no minimum").build());
        // Intentionally no BenefitCriteria: empty criteria = universally applicable

        // 10% discount — DAIRY_EGGS, ORGANIC, FRESH_PRODUCE, STAPLES, BEVERAGES
        TierBenefit discount = benefitRepository.save(TierBenefit.builder()
            .tier(tier).benefitType(BenefitType.DISCOUNT_PERCENT).benefitValue("10")
            .description("Extra 10% off across all trusted product categories").build());
        for (String category : new String[]{"DAIRY_EGGS", "ORGANIC", "FRESH_PRODUCE", "STAPLES", "BEVERAGES"}) {
            benefitCriteriaRepository.save(BenefitCriteria.builder()
                .benefit(discount).criteriaType(BenefitCriteriaType.PRODUCT_CATEGORY)
                .categoryName(category).build());
        }

        // Early access — no criteria
        benefitRepository.save(TierBenefit.builder()
            .tier(tier).benefitType(BenefitType.EARLY_ACCESS).benefitValue("true")
            .description("First look at new verified products before anyone else").build());

        // Priority support — no criteria
        benefitRepository.save(TierBenefit.builder()
            .tier(tier).benefitType(BenefitType.PRIORITY_SUPPORT).benefitValue("true")
            .description("Dedicated support — your concern resolved in 2 hours").build());

        // ₹100 off coupon on orders ≥ ₹999
        TierBenefit coupon100 = benefitRepository.save(TierBenefit.builder()
            .tier(tier).benefitType(BenefitType.EXCLUSIVE_COUPON).benefitValue("FCPLAT10")
            .description("₹100 off on any order above ₹999").build());
        benefitCriteriaRepository.save(BenefitCriteria.builder()
            .benefit(coupon100).criteriaType(BenefitCriteriaType.MIN_ORDER_VALUE)
            .threshold(new BigDecimal("999")).build());

        // Complimentary fresh produce box coupon
        TierBenefit freshBox = benefitRepository.save(TierBenefit.builder()
            .tier(tier).benefitType(BenefitType.EXCLUSIVE_COUPON).benefitValue("FCFRESH")
            .description("One complimentary fresh produce box per month").build());
        benefitCriteriaRepository.save(BenefitCriteria.builder()
            .benefit(freshBox).criteriaType(BenefitCriteriaType.PRODUCT_CATEGORY)
            .categoryName("FRESH_PRODUCE").build());

        criteriaRepository.save(TierCriteria.builder()
            .tier(tier).criteriaType(CriteriaType.ORDER_COUNT)
            .threshold(new BigDecimal("8")).build());
        criteriaRepository.save(TierCriteria.builder()
            .tier(tier).criteriaType(CriteriaType.ORDER_VALUE)
            .threshold(new BigDecimal("5000")).build());
        criteriaRepository.save(TierCriteria.builder()
            .tier(tier).criteriaType(CriteriaType.COHORT_MEMBERSHIP)
            .cohortName("FOUNDING_MEMBER").build());

        return tier;
    }
}
