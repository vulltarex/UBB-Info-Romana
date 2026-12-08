package domain;

import java.time.LocalDateTime;

/** Friend request sent by one user to another, identified by a database-generated Long ID. */
public class CererePrietenie extends Entity<Long> {
    private final Long from;
    private final Long to;
    private FriendRequestStatus status;
    private final LocalDateTime date;

    /**
     * Creates a friend request.
     * @param from the sender's user ID
     * @param to the recipient's user ID
     * @param status the current status
     * @param date the moment the request was sent
     */
    public CererePrietenie(Long from, Long to, FriendRequestStatus status, LocalDateTime date) {
        this.from = from;
        this.to = to;
        this.status = status;
        this.date = date;
    }

    /**
     * Returns the sender's ID.
     * @return the sender's user ID
     */
    public Long getFrom() {
        return from;
    }

    /**
     * Returns the recipient's ID.
     * @return the recipient's user ID
     */
    public Long getTo() {
        return to;
    }

    /**
     * Returns the current status.
     * @return PENDING, APPROVED or REJECTED
     */
    public FriendRequestStatus getStatus() {
        return status;
    }

    /**
     * Changes the status, when the recipient answers.
     * @param status the new status
     */
    public void setStatus(FriendRequestStatus status) {
        this.status = status;
    }

    /**
     * Returns the moment the request was sent.
     * @return the sending date and time
     */
    public LocalDateTime getDate() {
        return date;
    }

    /**
     * Tells whether this request connects the two users, in either direction.
     * @param firstId one user ID
     * @param secondId the other user ID
     * @return true for (firstId to secondId) or (secondId to firstId)
     */
    public boolean isBetween(Long firstId, Long secondId) {
        return (from.equals(firstId) && to.equals(secondId)) || (from.equals(secondId) && to.equals(firstId));
    }
}
