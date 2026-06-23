package in.co.firstclub.membership_service.repository;

import in.co.firstclub.membership_service.entity.TierCriteria;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface TierCriteriaRepository extends JpaRepository<TierCriteria, UUID> {

    List<TierCriteria> findByTierId(UUID tierId);
}
