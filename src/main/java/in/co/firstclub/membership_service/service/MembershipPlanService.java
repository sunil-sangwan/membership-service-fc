package in.co.firstclub.membership_service.service;

import in.co.firstclub.membership_service.dto.response.MembershipPlanResponse;
import in.co.firstclub.membership_service.entity.MembershipPlan;
import in.co.firstclub.membership_service.exception.MembershipException;
import in.co.firstclub.membership_service.repository.MembershipPlanRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MembershipPlanService {

    private final MembershipPlanRepository planRepository;

    public List<MembershipPlanResponse> getAllActivePlans() {
        return planRepository.findByActiveTrue().stream()
            .map(this::toResponse)
            .collect(Collectors.toList());
    }

    public MembershipPlanResponse getPlanById(UUID planId) {
        return planRepository.findById(planId)
            .map(this::toResponse)
            .orElseThrow(() -> new MembershipException("Plan not found: " + planId, HttpStatus.NOT_FOUND));
    }

    public MembershipPlan getPlanEntityById(UUID planId) {
        return planRepository.findById(planId)
            .orElseThrow(() -> new MembershipException("Plan not found: " + planId, HttpStatus.NOT_FOUND));
    }

    private MembershipPlanResponse toResponse(MembershipPlan plan) {
        return MembershipPlanResponse.builder()
            .id(plan.getId())
            .name(plan.getName())
            .price(plan.getPrice())
            .durationInDays(plan.getDurationInDays())
            .description(plan.getDescription())
            .active(plan.isActive())
            .build();
    }
}
