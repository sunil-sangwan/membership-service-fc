package in.co.firstclub.membership_service.controller;

import in.co.firstclub.membership_service.dto.request.EligibilityCheckRequest;
import in.co.firstclub.membership_service.dto.request.SubscribeRequest;
import in.co.firstclub.membership_service.dto.request.TierChangeRequest;
import in.co.firstclub.membership_service.dto.response.BenefitsCheckResponse;
import in.co.firstclub.membership_service.dto.response.UserMembershipResponse;
import in.co.firstclub.membership_service.service.BenefitService;
import in.co.firstclub.membership_service.service.MembershipSubscriptionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/subscriptions")
@RequiredArgsConstructor
public class MembershipSubscriptionController {

    private final MembershipSubscriptionService subscriptionService;
    private final BenefitService benefitService;

    @PostMapping
    public ResponseEntity<UserMembershipResponse> subscribe(@Valid @RequestBody SubscribeRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(subscriptionService.subscribe(request));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<UserMembershipResponse> getUserMembership(@PathVariable String userId) {
        return ResponseEntity.ok(subscriptionService.getUserMembership(userId));
    }

    @GetMapping("/user/{userId}/benefits")
    public ResponseEntity<BenefitsCheckResponse> getUserBenefits(@PathVariable String userId) {
        return ResponseEntity.ok(benefitService.getUserActiveBenefits(userId));
    }

    @PutMapping("/{subscriptionId}/upgrade")
    public ResponseEntity<UserMembershipResponse> upgradeTier(
            @PathVariable UUID subscriptionId,
            @Valid @RequestBody TierChangeRequest request) {
        return ResponseEntity.ok(subscriptionService.upgradeTier(subscriptionId, request));
    }

    @PutMapping("/{subscriptionId}/downgrade")
    public ResponseEntity<UserMembershipResponse> downgradeTier(
            @PathVariable UUID subscriptionId,
            @Valid @RequestBody TierChangeRequest request) {
        return ResponseEntity.ok(subscriptionService.downgradeTier(subscriptionId, request));
    }

    @PutMapping("/{subscriptionId}/cancel")
    public ResponseEntity<Void> cancelSubscription(@PathVariable UUID subscriptionId) {
        subscriptionService.cancelSubscription(subscriptionId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/user/{userId}/evaluate-tier")
    public ResponseEntity<UserMembershipResponse> evaluateAndPromoteTier(
            @PathVariable String userId,
            @RequestBody EligibilityCheckRequest request) {
        return ResponseEntity.ok(subscriptionService.evaluateAndPromoteTier(userId, request));
    }
}
