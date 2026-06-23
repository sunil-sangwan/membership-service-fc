package in.co.firstclub.membership_service.exception;

import org.springframework.http.HttpStatus;

public class InvalidTierTransitionException extends MembershipException {

    public InvalidTierTransitionException(String message) {
        super(message, HttpStatus.BAD_REQUEST);
    }
}
