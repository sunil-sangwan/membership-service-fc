package in.co.firstclub.membership_service.repository;

import in.co.firstclub.membership_service.entity.BenefitCriteria;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface BenefitCriteriaRepository extends JpaRepository<BenefitCriteria, UUID> {

    List<BenefitCriteria> findByBenefitId(UUID benefitId);
}
