package in.co.firstclub.membership_service.dto.response;

import in.co.firstclub.membership_service.enums.PlanType;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.util.UUID;

@Data
@Builder
public class MembershipPlanResponse {

    private UUID id;
    private PlanType name;
    private BigDecimal price;
    private int durationInDays;
    private String description;
    private boolean active;
}
