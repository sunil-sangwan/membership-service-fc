package in.co.firstclub.membership_service.controller;

import in.co.firstclub.membership_service.dto.response.BenefitResponse;
import in.co.firstclub.membership_service.dto.response.MembershipTierResponse;
import in.co.firstclub.membership_service.service.MembershipTierService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/tiers")
@RequiredArgsConstructor
public class MembershipTierController {

    private final MembershipTierService tierService;

    @GetMapping
    public ResponseEntity<List<MembershipTierResponse>> getAllTiers() {
        return ResponseEntity.ok(tierService.getAllActiveTiers());
    }

    @GetMapping("/{tierId}")
    public ResponseEntity<MembershipTierResponse> getTierById(@PathVariable UUID tierId) {
        return ResponseEntity.ok(tierService.getTierById(tierId));
    }

    @GetMapping("/{tierId}/benefits")
    public ResponseEntity<List<BenefitResponse>> getTierBenefits(@PathVariable UUID tierId) {
        return ResponseEntity.ok(tierService.getTierBenefits(tierId));
    }
}
