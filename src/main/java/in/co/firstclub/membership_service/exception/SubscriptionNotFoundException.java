package in.co.firstclub.membership_service.exception;

import org.springframework.http.HttpStatus;

import java.util.UUID;

public class SubscriptionNotFoundException extends MembershipException {

    public SubscriptionNotFoundException(UUID subscriptionId) {
        super("Subscription not found: " + subscriptionId, HttpStatus.NOT_FOUND);
    }

    public SubscriptionNotFoundException(String userId) {
        super("No active membership found for user: " + userId, HttpStatus.NOT_FOUND);
    }
}
