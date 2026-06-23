package in.co.firstclub.membership_service.repository;

import in.co.firstclub.membership_service.entity.MembershipTier;
import in.co.firstclub.membership_service.enums.TierName;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface MembershipTierRepository extends JpaRepository<MembershipTier, UUID> {

    List<MembershipTier> findAllByActiveTrueOrderByDisplayOrderAsc();

    Optional<MembershipTier> findByNameAndActiveTrue(TierName name);
}
