package in.co.firstclub.membership_service.dto.response;

import in.co.firstclub.membership_service.enums.BenefitType;
import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class BenefitResponse {

    private BenefitType benefitType;
    private String benefitValue;
    private String description;
    private List<BenefitCriteriaResponse> applicableTo;
}
