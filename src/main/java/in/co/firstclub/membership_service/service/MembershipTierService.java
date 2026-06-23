package in.co.firstclub.membership_service.service;

import in.co.firstclub.membership_service.dto.response.BenefitCriteriaResponse;
import in.co.firstclub.membership_service.dto.response.BenefitResponse;
import in.co.firstclub.membership_service.dto.response.MembershipTierResponse;
import in.co.firstclub.membership_service.entity.BenefitCriteria;
import in.co.firstclub.membership_service.entity.MembershipTier;
import in.co.firstclub.membership_service.entity.TierBenefit;
import in.co.firstclub.membership_service.exception.MembershipException;
import in.co.firstclub.membership_service.repository.MembershipTierRepository;
import in.co.firstclub.membership_service.repository.TierBenefitRepository;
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
public class MembershipTierService {

    private final MembershipTierRepository tierRepository;
    private final TierBenefitRepository benefitRepository;

    public List<MembershipTierResponse> getAllActiveTiers() {
        return tierRepository.findAllByActiveTrueOrderByDisplayOrderAsc().stream()
            .map(this::toResponse)
            .collect(Collectors.toList());
    }

    public MembershipTierResponse getTierById(UUID tierId) {
        return tierRepository.findById(tierId)
            .map(this::toResponse)
            .orElseThrow(() -> new MembershipException("Tier not found: " + tierId, HttpStatus.NOT_FOUND));
    }

    public List<BenefitResponse> getTierBenefits(UUID tierId) {
        return benefitRepository.findByTierId(tierId).stream()
            .map(this::toBenefitResponse)
            .collect(Collectors.toList());
    }

    public MembershipTier getTierEntityById(UUID tierId) {
        return tierRepository.findById(tierId)
            .orElseThrow(() -> new MembershipException("Tier not found: " + tierId, HttpStatus.NOT_FOUND));
    }

    private MembershipTierResponse toResponse(MembershipTier tier) {
        List<BenefitResponse> benefits = tier.getBenefits().stream()
            .map(this::toBenefitResponse)
            .collect(Collectors.toList());
        return MembershipTierResponse.builder()
            .id(tier.getId())
            .name(tier.getName())
            .displayOrder(tier.getDisplayOrder())
            .description(tier.getDescription())
            .active(tier.isActive())
            .benefits(benefits)
            .build();
    }

    public BenefitResponse toBenefitResponse(TierBenefit benefit) {
        List<BenefitCriteriaResponse> criteria = benefit.getCriteria().stream()
            .map(c -> BenefitCriteriaResponse.builder()
                .criteriaType(c.getCriteriaType())
                .threshold(c.getThreshold())
                .categoryName(c.getCategoryName())
                .build())
            .collect(Collectors.toList());
        return BenefitResponse.builder()
            .benefitType(benefit.getBenefitType())
            .benefitValue(benefit.getBenefitValue())
            .description(benefit.getDescription())
            .applicableTo(criteria)
            .build();
    }
}
