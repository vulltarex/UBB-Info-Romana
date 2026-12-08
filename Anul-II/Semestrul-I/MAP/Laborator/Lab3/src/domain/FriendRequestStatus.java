package domain;

/** Lifecycle of a friend request: it starts PENDING and is answered exactly once. */
public enum FriendRequestStatus {
    /** Sent, waiting for the recipient's answer. */
    PENDING,
    /** Accepted by the recipient; the friendship was created. */
    APPROVED,
    /** Declined by the recipient. */
    REJECTED
}
