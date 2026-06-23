package in.co.firstclub.membership_service.service.strategy;

import in.co.firstclub.membership_service.dto.request.EligibilityCheckRequest;
import in.co.firstclub.membership_service.entity.TierCriteria;
import in.co.firstclub.membership_service.enums.CriteriaType;
import org.springframework.stereotype.Component;

@Component
public class OrderValueStrategy implements TierEvaluationStrategy {

    @Override
    public CriteriaType supportedType() {
        return CriteriaType.ORDER_VALUE;
    }

    @Override
    public boolean evaluate(TierCriteria criteria, EligibilityCheckRequest request) {
        return criteria.getThreshold() != null
            && request.getTotalOrderValue() != null
            && request.getTotalOrderValue().compareTo(criteria.getThreshold()) >= 0;
    }
}
