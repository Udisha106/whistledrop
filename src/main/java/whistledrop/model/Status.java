package whistledrop.model;

public enum Status {
    SUBMITTED, UNDER_REVIEW, RESOLVED, DISMISSED;

    public boolean canTransitionTo(Status next) {
        return switch (this) {
            case SUBMITTED -> next == UNDER_REVIEW;
            case UNDER_REVIEW -> next == RESOLVED || next == DISMISSED;
            case RESOLVED, DISMISSED -> false;
        };
    }
}