package in.co.firstclub.membership_service.repository;

import in.co.firstclub.membership_service.entity.UserMembership;
import in.co.firstclub.membership_service.enums.MembershipStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserMembershipRepository extends JpaRepository<UserMembership, UUID> {

    Optional<UserMembership> findByUserIdAndStatus(String userId, MembershipStatus status);

    List<UserMembership> findByUserIdOrderByCreatedAtDesc(String userId);

    boolean existsByUserIdAndStatus(String userId, MembershipStatus status);

    // Pessimistic write lock for the subscribe operation to prevent duplicate subscriptions
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT um FROM UserMembership um WHERE um.userId = :userId AND um.status = :status")
    Optional<UserMembership> findByUserIdAndStatusWithLock(@Param("userId") String userId,
                                                           @Param("status") MembershipStatus status);
}
