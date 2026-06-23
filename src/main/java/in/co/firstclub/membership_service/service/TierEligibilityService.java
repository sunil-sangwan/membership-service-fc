package in.co.firstclub.membership_service.service;

import in.co.firstclub.membership_service.dto.request.EligibilityCheckRequest;
import in.co.firstclub.membership_service.entity.MembershipTier;
import in.co.firstclub.membership_service.entity.TierCriteria;
import in.co.firstclub.membership_service.enums.CriteriaType;
import in.co.firstclub.membership_service.repository.MembershipTierRepository;
import in.co.firstclub.membership_service.service.strategy.TierEvaluationStrategy;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TierEligibilityService {

    private final MembershipTierRepository tierRepository;
    private final List<TierEvaluationStrategy> strategies;

    // Lazily built strategy map: CriteriaType → Strategy
    private Map<CriteriaType, TierEvaluationStrategy> strategyMap;

    /**
     * Returns the highest eligible tier based on the request data.
     * Tiers are ordered by displayOrder ascending; we scan all and return the highest match.
     */
    public Optional<MembershipTier> findHighestEligibleTier(EligibilityCheckRequest request) {
        List<MembershipTier> tiers = tierRepository.findAllByActiveTrueOrderByDisplayOrderAsc();
        Map<CriteriaType, TierEvaluationStrategy> map = getStrategyMap();

        MembershipTier highest = null;
        for (MembershipTier tier : tiers) {
            if (isTierEligible(tier, request, map)) {
                highest = tier;
            }
        }
        return Optional.ofNullable(highest);
    }

    /**
     * A tier is eligible if ANY of its criteria pass (OR logic across criteria of different types).
     * Within the same criteria type, at least one must pass.
     */
    private boolean isTierEligible(MembershipTier tier,
                                   EligibilityCheckRequest request,
                                   Map<in.co.firstclub.membership_service.enums.CriteriaType, TierEvaluationStrategy> map) {
        List<TierCriteria> criteriaList = tier.getCriteria();
        if (criteriaList.isEmpty()) {
            return true; // No criteria = universally eligible (e.g., Silver base tier)
        }
        return criteriaList.stream().anyMatch(c -> {
            TierEvaluationStrategy strategy = map.get(c.getCriteriaType());
            return strategy != null && strategy.evaluate(c, request);
        });
    }

    private Map<in.co.firstclub.membership_service.enums.CriteriaType, TierEvaluationStrategy> getStrategyMap() {
        if (strategyMap == null) {
            strategyMap = strategies.stream()
                .collect(Collectors.toMap(TierEvaluationStrategy::supportedType, Function.identity()));
        }
        return strategyMap;
    }
}
