package repository.db;

import domain.CererePrietenie;
import domain.FriendRequestStatus;
import domain.validator.Validator;
import repository.Repository;
import repository.RepositoryException;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/**
 * JDBC persistence for friend requests in PostgreSQL (table friend_requests).
 */
public class CererePrietenieDbRepository implements Repository<Long, CererePrietenie> {
    private static final String COLUMNS = "id, from_id, to_id, status, date";
    private final Validator<CererePrietenie> validator;
    private final String url;
    private final String user;
    private final String password;

    /**
     * Creates a CererePrietenieDbRepository instance.
     * @param validator the validation strategy for friend requests
     * @param url the configured connection URL
     * @param user the configured database user
     * @param password the configured database password
     * @throws IllegalArgumentException if a dependency is null
     */
    public CererePrietenieDbRepository(Validator<CererePrietenie> validator, String url, String user, String password) {
        if (validator == null || url == null || user == null || password == null) {
            throw new IllegalArgumentException("Parametrii repository-ului DB nu pot fi null!");
        }
        this.validator = validator;
        this.url = url;
        this.user = user;
        this.password = password;
    }

    /** Builds a request from the current row of the result set. */
    private CererePrietenie extract(ResultSet rs) throws SQLException {
        CererePrietenie request = new CererePrietenie(rs.getLong("from_id"), rs.getLong("to_id"),
                FriendRequestStatus.valueOf(rs.getString("status")), rs.getTimestamp("date").toLocalDateTime());
        request.setId(rs.getLong("id"));
        return request;
    }

    /**
     * Finds a friend request by its identifier.
     * @param id the request ID
     * @return the request found, or null if absent
     * @throws IllegalArgumentException if id is null
     * @throws RepositoryException if database lookup fails
     */
    @Override
    public CererePrietenie findOne(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("ID-ul nu poate fi null!");
        }
        String sql = "SELECT " + COLUMNS + " FROM friend_requests WHERE id = ?";
        try (Connection connection = DriverManager.getConnection(url, user, password);
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? extract(rs) : null;
            }
        } catch (SQLException e) {
            throw DbExceptionHelper.wrap(e, "cautarea cererii de prietenie");
        }
    }

    /**
     * Returns all friend requests, newest first.
     * @return list of all friend requests
     * @throws RepositoryException if database query fails
     */
    @Override
    public Iterable<CererePrietenie> findAll() {
        List<CererePrietenie> requests = new ArrayList<>();
        String sql = "SELECT " + COLUMNS + " FROM friend_requests ORDER BY date DESC, id DESC";
        try (Connection connection = DriverManager.getConnection(url, user, password);
             PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                requests.add(extract(rs));
            }
            return requests;
        } catch (SQLException e) {
            throw DbExceptionHelper.wrap(e, "citirea cererilor de prietenie");
        }
    }

    /**
     * Inserts a friend request, obtaining the generated identifier.
     * @param entity the request to save
     * @return null on insertion
     * @throws IllegalArgumentException if entity is null
     * @throws domain.validator.ValidationException if request validation fails
     * @throws RepositoryException if database insertion fails
     */
    @Override
    public CererePrietenie save(CererePrietenie entity) {
        if (entity == null) {
            throw new IllegalArgumentException("Entitatea nu poate fi null!");
        }
        validator.validate(entity);
        String sql = "INSERT INTO friend_requests (from_id, to_id, status, date) VALUES (?, ?, ?, ?)";
        try (Connection connection = DriverManager.getConnection(url, user, password);
             PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, entity.getFrom());
            ps.setLong(2, entity.getTo());
            ps.setString(3, entity.getStatus().name());
            ps.setTimestamp(4, Timestamp.valueOf(entity.getDate()));
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    entity.setId(rs.getLong(1));
                }
            }
            return null;
        } catch (SQLException e) {
            throw DbExceptionHelper.wrap(e, "salvarea cererii de prietenie");
        }
    }

    /**
     * Removes a friend request by identifier.
     * @param id the identifier of the request to delete
     * @return the removed request, or null if absent
     * @throws IllegalArgumentException if id is null
     * @throws RepositoryException if database deletion fails
     */
    @Override
    public CererePrietenie delete(Long id) {
        CererePrietenie existing = findOne(id);
        if (existing == null) {
            return null;
        }
        String sql = "DELETE FROM friend_requests WHERE id = ?";
        try (Connection connection = DriverManager.getConnection(url, user, password);
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
            return existing;
        } catch (SQLException e) {
            throw DbExceptionHelper.wrap(e, "stergerea cererii de prietenie");
        }
    }

    /**
     * Updates the status of an existing friend request (sender, recipient and date never change).
     * @param entity the request with its new status
     * @return null on successful update, or entity if the ID was not found
     * @throws IllegalArgumentException if entity or its ID is null
     * @throws domain.validator.ValidationException if validation fails
     * @throws RepositoryException if database update fails
     */
    @Override
    public CererePrietenie update(CererePrietenie entity) {
        if (entity == null || entity.getID() == null) {
            throw new IllegalArgumentException("Cererea si ID-ul ei nu pot fi null!");
        }
        validator.validate(entity);
        String sql = "UPDATE friend_requests SET status = ? WHERE id = ?";
        try (Connection connection = DriverManager.getConnection(url, user, password);
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, entity.getStatus().name());
            ps.setLong(2, entity.getID());
            return ps.executeUpdate() == 0 ? entity : null;
        } catch (SQLException e) {
            throw DbExceptionHelper.wrap(e, "actualizarea cererii de prietenie");
        }
    }
}
