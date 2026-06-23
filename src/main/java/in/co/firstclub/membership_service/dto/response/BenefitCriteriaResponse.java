package in.co.firstclub.membership_service.dto.response;

import in.co.firstclub.membership_service.enums.BenefitCriteriaType;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class BenefitCriteriaResponse {

    private BenefitCriteriaType criteriaType;
    private BigDecimal threshold;
    private String categoryName;
}
