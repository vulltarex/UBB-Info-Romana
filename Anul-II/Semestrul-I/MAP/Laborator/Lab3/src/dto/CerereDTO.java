package dto;

import domain.FriendRequestStatus;

import java.time.LocalDateTime;

/**
 * View DTO: one row of the "received requests" table, with the sender's name instead of only his ID.
 * @param id the request ID
 * @param fromId the sender's ID
 * @param fromName the sender's full name
 * @param status the request status
 * @param date when the request was sent
 */
public record CerereDTO(Long id, Long fromId, String fromName, FriendRequestStatus status, LocalDateTime date) {
}
