package in.co.firstclub.membership_service.exception;

import org.springframework.http.HttpStatus;

public class AlreadySubscribedException extends MembershipException {

    public AlreadySubscribedException(String userId) {
        super("User '" + userId + "' already has an active membership.", HttpStatus.CONFLICT);
    }
}
