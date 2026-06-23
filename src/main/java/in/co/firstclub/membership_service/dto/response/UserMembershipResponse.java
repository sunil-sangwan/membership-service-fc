package in.co.firstclub.membership_service.dto.response;

import in.co.firstclub.membership_service.enums.MembershipStatus;
import in.co.firstclub.membership_service.enums.PlanType;
import in.co.firstclub.membership_service.enums.TierName;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
public class UserMembershipResponse {

    private UUID id;
    private String userId;
    private UUID tierId;
    private PlanType planName;
    private TierName tierName;
    private MembershipStatus status;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private long daysRemaining;
    private boolean autoRenewal;
}
