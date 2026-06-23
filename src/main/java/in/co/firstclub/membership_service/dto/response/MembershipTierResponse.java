package in.co.firstclub.membership_service.dto.response;

import in.co.firstclub.membership_service.enums.TierName;
import lombok.Builder;
import lombok.Data;

import java.util.List;
import java.util.UUID;

@Data
@Builder
public class MembershipTierResponse {

    private UUID id;
    private TierName name;
    private int displayOrder;
    private String description;
    private boolean active;
    private List<BenefitResponse> benefits;
}
