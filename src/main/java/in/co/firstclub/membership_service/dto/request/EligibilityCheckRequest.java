package in.co.firstclub.membership_service.dto.request;

import lombok.Data;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Data
public class EligibilityCheckRequest {

    private int orderCount;

    private BigDecimal totalOrderValue = BigDecimal.ZERO;

    private List<String> cohortNames = new ArrayList<>();
}
