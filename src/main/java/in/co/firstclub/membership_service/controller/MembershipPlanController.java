package in.co.firstclub.membership_service.controller;

import in.co.firstclub.membership_service.dto.response.MembershipPlanResponse;
import in.co.firstclub.membership_service.service.MembershipPlanService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/plans")
@RequiredArgsConstructor
public class MembershipPlanController {

    private final MembershipPlanService planService;

    @GetMapping
    public ResponseEntity<List<MembershipPlanResponse>> getAllPlans() {
        return ResponseEntity.ok(planService.getAllActivePlans());
    }

    @GetMapping("/{planId}")
    public ResponseEntity<MembershipPlanResponse> getPlanById(@PathVariable UUID planId) {
        return ResponseEntity.ok(planService.getPlanById(planId));
    }
}
