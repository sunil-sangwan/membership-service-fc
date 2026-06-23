package in.co.firstclub.membership_service.dto.response;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
public class BenefitsCheckResponse {

    private String userId;
    private String tierName;
    private boolean hasFreeDelivery;
    private BigDecimal discountPercent;
    private boolean hasEarlyAccess;
    private boolean hasPrioritySupport;
    private List<String> exclusiveCoupons;
    // Full benefit list with machine-readable applicability criteria for checkout integration
    private List<BenefitResponse> benefits;
}
