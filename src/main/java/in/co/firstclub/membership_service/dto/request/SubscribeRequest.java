package in.co.firstclub.membership_service.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.UUID;

@Data
public class SubscribeRequest {

    @NotBlank(message = "userId is required")
    private String userId;

    @NotNull(message = "planId is required")
    private UUID planId;

    @NotNull(message = "tierId is required")
    private UUID tierId;
}
