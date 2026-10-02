package whistledrop.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class StatusTest {

    @Test
    void validTransitionsAreAllowed() {
        assertTrue(Status.SUBMITTED.canTransitionTo(Status.UNDER_REVIEW));
        assertTrue(Status.UNDER_REVIEW.canTransitionTo(Status.RESOLVED));
        assertTrue(Status.UNDER_REVIEW.canTransitionTo(Status.DISMISSED));
    }

    @Test
    void skippingOrGoingBackwardsIsRejected() {
        assertFalse(Status.SUBMITTED.canTransitionTo(Status.RESOLVED));
        assertFalse(Status.SUBMITTED.canTransitionTo(Status.DISMISSED));
        assertFalse(Status.UNDER_REVIEW.canTransitionTo(Status.SUBMITTED));
    }

    @Test
    void closedStatusesAreFinal() {
        for (Status next : Status.values()) {
            assertFalse(Status.RESOLVED.canTransitionTo(next));
            assertFalse(Status.DISMISSED.canTransitionTo(next));
        }
    }
}