package model;

/** The enum also contains the workflow rule so all callers use the same rule. */
public enum ClaimStatus {
    SUBMITTED, UNDER_REVIEW, APPROVED, REJECTED, REIMBURSED;

    public boolean canMoveTo(ClaimStatus next) {
        if (next == null) return false;
        switch (this) {
            case SUBMITTED:
                return next == UNDER_REVIEW;
            case UNDER_REVIEW:
                return next == APPROVED || next == REJECTED;
            case APPROVED:
                return next == REIMBURSED;
            default:
                return false; // REJECTED and REIMBURSED are final states.
        }
    }
}
