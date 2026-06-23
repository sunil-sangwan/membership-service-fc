package in.co.firstclub.membership_service.service.strategy;

import in.co.firstclub.membership_service.dto.request.EligibilityCheckRequest;
import in.co.firstclub.membership_service.entity.TierCriteria;
import in.co.firstclub.membership_service.enums.CriteriaType;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class OrderCountStrategy implements TierEvaluationStrategy {

    @Override
    public CriteriaType supportedType() {
        return CriteriaType.ORDER_COUNT;
    }

    @Override
    public boolean evaluate(TierCriteria criteria, EligibilityCheckRequest request) {
        return criteria.getThreshold() != null
            && BigDecimal.valueOf(request.getOrderCount()).compareTo(criteria.getThreshold()) >= 0;
    }
}
