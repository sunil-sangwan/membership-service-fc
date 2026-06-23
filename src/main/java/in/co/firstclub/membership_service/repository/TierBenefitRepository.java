package in.co.firstclub.membership_service.repository;

import in.co.firstclub.membership_service.entity.TierBenefit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface TierBenefitRepository extends JpaRepository<TierBenefit, UUID> {

    List<TierBenefit> findByTierId(UUID tierId);
}
