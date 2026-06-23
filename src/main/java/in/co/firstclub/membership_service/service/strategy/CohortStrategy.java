package in.co.firstclub.membership_service.service.strategy;

import in.co.firstclub.membership_service.dto.request.EligibilityCheckRequest;
import in.co.firstclub.membership_service.entity.TierCriteria;
import in.co.firstclub.membership_service.enums.CriteriaType;
import org.springframework.stereotype.Component;

@Component
public class CohortStrategy implements TierEvaluationStrategy {

    @Override
    public CriteriaType supportedType() {
        return CriteriaType.COHORT_MEMBERSHIP;
    }

    @Override
    public boolean evaluate(TierCriteria criteria, EligibilityCheckRequest request) {
        return criteria.getCohortName() != null
            && request.getCohortNames() != null
            && request.getCohortNames().contains(criteria.getCohortName());
    }
}
