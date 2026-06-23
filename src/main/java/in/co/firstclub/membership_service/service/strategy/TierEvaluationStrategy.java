package in.co.firstclub.membership_service.service.strategy;

import in.co.firstclub.membership_service.dto.request.EligibilityCheckRequest;
import in.co.firstclub.membership_service.entity.TierCriteria;
import in.co.firstclub.membership_service.enums.CriteriaType;

public interface TierEvaluationStrategy {

    CriteriaType supportedType();

    boolean evaluate(TierCriteria criteria, EligibilityCheckRequest request);
}
