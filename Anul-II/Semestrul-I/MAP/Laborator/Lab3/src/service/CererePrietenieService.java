package service;

import domain.CererePrietenie;
import domain.FriendRequestStatus;
import domain.Friendship;
import domain.User;
import dto.CerereDTO;
import repository.FriendshipRepository;
import repository.Repository;
import repository.UserRepository;
import util.events.ChangeEventType;
import util.events.EntityChangeEvent;
import util.observer.Observable;
import util.observer.Observer;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Friend request rules: who may send, who may answer, and what an approval creates.
 * Observers are notified after every send and every answer.
 */
public class CererePrietenieService implements Observable<EntityChangeEvent> {
    private final UserRepository userRepo;
    private final FriendshipRepository friendshipRepo;
    private final Repository<Long, CererePrietenie> requestRepo;
    private final List<Observer<EntityChangeEvent>> observers = new ArrayList<>();

    /**
     * Creates a CererePrietenieService instance.
     * @param userRepo the users repository
     * @param friendshipRepo the friendships repository
     * @param requestRepo the friend requests repository
     * @throws IllegalArgumentException if a repository is null
     */
    public CererePrietenieService(UserRepository userRepo, FriendshipRepository friendshipRepo,
                                  Repository<Long, CererePrietenie> requestRepo) {
        if (userRepo == null || friendshipRepo == null || requestRepo == null) {
            throw new IllegalArgumentException("Repository-urile nu pot fi null!");
        }
        this.userRepo = userRepo;
        this.friendshipRepo = friendshipRepo;
        this.requestRepo = requestRepo;
    }

    /**
     * Sends a PENDING friend request.
     * @param fromId the sender's ID
     * @param toId the recipient's ID
     * @return the saved request, with its generated ID
     * @throws IllegalArgumentException if an ID is null, the users are already friends,
     *                                  or a PENDING request already exists between them (in either direction)
     * @throws ServiceException if a user does not exist
     * @throws domain.validator.ValidationException if the user invites himself
     * @throws repository.RepositoryException if persistence fails
     */
    public CererePrietenie sendRequest(Long fromId, Long toId) {
        findUser(fromId);
        findUser(toId);
        CererePrietenie request = new CererePrietenie(fromId, toId, FriendRequestStatus.PENDING, LocalDateTime.now());
        if (!fromId.equals(toId)) {
            if (friendshipRepo.findOne(Friendship.createID(fromId, toId)) != null) {
                throw new IllegalArgumentException("Sunteti deja prieteni!");
            }
            boolean pendingExists = !requestRepo.findAll(r -> r.getStatus() == FriendRequestStatus.PENDING
                    && r.isBetween(fromId, toId)).isEmpty();
            if (pendingExists) {
                throw new IllegalArgumentException("Exista deja o cerere in asteptare intre cei doi utilizatori!");
            }
        }
        requestRepo.save(request);   // the validator rejects fromId == toId
        notifyObservers(new EntityChangeEvent(ChangeEventType.ADD, request));
        return request;
    }

    /**
     * Answers a PENDING request; on approval the friendship is saved.
     * @param requestId the request ID
     * @param currentUserId the user who answers; must be the recipient
     * @param accept true to approve, false to reject
     * @throws IllegalArgumentException if an ID is null, the user is not the recipient
     *                                  or the request was already answered
     * @throws ServiceException if the request does not exist
     * @throws repository.RepositoryException if persistence fails
     */
    public void respond(Long requestId, Long currentUserId, boolean accept) {
        if (requestId == null || currentUserId == null) throw new IllegalArgumentException("ID-urile nu pot fi null!");
        CererePrietenie request = Optional.ofNullable(requestRepo.findOne(requestId))
                .orElseThrow(() -> new ServiceException("Cererea nu exista!"));
        if (!request.getTo().equals(currentUserId)) {
            throw new IllegalArgumentException("Doar destinatarul poate raspunde la cerere!");
        }
        if (request.getStatus() != FriendRequestStatus.PENDING) {
            throw new IllegalArgumentException("Cererea a primit deja raspuns: " + request.getStatus());
        }
        request.setStatus(accept ? FriendRequestStatus.APPROVED : FriendRequestStatus.REJECTED);
        requestRepo.update(request);
        if (accept) {
            friendshipRepo.save(new Friendship(request.getFrom(), request.getTo(), LocalDateTime.now()));
        }
        notifyObservers(new EntityChangeEvent(ChangeEventType.UPDATE, request));
    }

    /**
     * Returns the requests received by a user, newest first, with the sender's name.
     * @param userId the recipient's ID
     * @return one DTO per received request, of any status
     * @throws IllegalArgumentException if userId is null
     * @throws repository.RepositoryException if persistence fails
     */
    public List<CerereDTO> findReceived(Long userId) {
        if (userId == null) throw new IllegalArgumentException("ID-ul nu poate fi null!");
        return requestRepo.findAll(r -> r.getTo().equals(userId)).stream()
                .map(r -> new CerereDTO(r.getID(), r.getFrom(), fullName(r.getFrom()), r.getStatus(), r.getDate()))
                .collect(Collectors.toList());
    }

    private String fullName(Long id) {
        User u = userRepo.findOne(id);
        return u == null ? "(sters)" : u.getFirstName() + " " + u.getLastName();
    }

    private User findUser(Long id) {
        if (id == null) throw new IllegalArgumentException("ID-ul nu poate fi null!");
        return Optional.ofNullable(userRepo.findOne(id))
                .orElseThrow(() -> new ServiceException("Utilizatorul cu ID-ul " + id + " nu exista!"));
    }

    /** {@inheritDoc} */
    @Override
    public void addObserver(Observer<EntityChangeEvent> observer) {
        observers.add(observer);
    }

    /** {@inheritDoc} */
    @Override
    public void removeObserver(Observer<EntityChangeEvent> observer) {
        observers.remove(observer);
    }

    /** {@inheritDoc} */
    @Override
    public void notifyObservers(EntityChangeEvent event) {
        observers.forEach(observer -> observer.update(event));
    }
}
