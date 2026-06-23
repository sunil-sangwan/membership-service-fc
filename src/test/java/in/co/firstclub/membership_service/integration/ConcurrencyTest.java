package in.co.firstclub.membership_service.integration;

import in.co.firstclub.membership_service.dto.request.SubscribeRequest;
import in.co.firstclub.membership_service.entity.MembershipPlan;
import in.co.firstclub.membership_service.entity.MembershipTier;
import in.co.firstclub.membership_service.enums.MembershipStatus;
import in.co.firstclub.membership_service.repository.MembershipPlanRepository;
import in.co.firstclub.membership_service.repository.MembershipTierRepository;
import in.co.firstclub.membership_service.repository.UserMembershipRepository;
import in.co.firstclub.membership_service.service.MembershipSubscriptionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class ConcurrencyTest {

    @Autowired MembershipSubscriptionService subscriptionService;
    @Autowired MembershipPlanRepository planRepository;
    @Autowired MembershipTierRepository tierRepository;
    @Autowired UserMembershipRepository membershipRepository;

    private MembershipPlan plan;
    private MembershipTier tier;

    @BeforeEach
    void setUp() {
        membershipRepository.deleteAll();
        plan = planRepository.findByActiveTrue().get(0);
        tier = tierRepository.findAllByActiveTrueOrderByDisplayOrderAsc().get(0);
    }

    @Test
    void onlyOneSubscriptionShouldSucceedForConcurrentRequests() throws InterruptedException {
        String userId = "concurrent-user-" + UUID.randomUUID();
        int threadCount = 10;

        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch startLatch = new CountDownLatch(1);
        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger failureCount = new AtomicInteger(0);

        List<Future<?>> futures = new ArrayList<>();
        for (int i = 0; i < threadCount; i++) {
            futures.add(executor.submit(() -> {
                try {
                    startLatch.await(); // All threads start at the same time
                    SubscribeRequest req = new SubscribeRequest();
                    req.setUserId(userId);
                    req.setPlanId(plan.getId());
                    req.setTierId(tier.getId());
                    subscriptionService.subscribe(req);
                    successCount.incrementAndGet();
                } catch (Exception e) {
                    failureCount.incrementAndGet();
                }
                return null;
            }));
        }

        startLatch.countDown(); // Release all threads simultaneously
        for (Future<?> f : futures) {
            try { f.get(); } catch (Exception ignored) {}
        }
        executor.shutdown();

        long activeCount = membershipRepository
            .findByUserIdOrderByCreatedAtDesc(userId).stream()
            .filter(m -> m.getStatus() == MembershipStatus.ACTIVE)
            .count();

        assertThat(successCount.get()).isEqualTo(1);
        assertThat(activeCount).isEqualTo(1);
        assertThat(failureCount.get()).isEqualTo(threadCount - 1);
    }
}
