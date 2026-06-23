package in.co.firstclub.membership_service.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.UUID;

@Data
public class TierChangeRequest {

    @NotNull(message = "targetTierId is required")
    private UUID targetTierId;
}
