-- Laboratorul 7: tabela pentru cererile de prietenie (ruleaza dupa schema.sql)

CREATE TABLE IF NOT EXISTS friend_requests (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    from_id BIGINT NOT NULL,
    to_id BIGINT NOT NULL,
    status VARCHAR(10) NOT NULL,
    date TIMESTAMP NOT NULL,
    CHECK (from_id <> to_id),
    CHECK (status IN ('PENDING', 'APPROVED', 'REJECTED')),
    CONSTRAINT fk_request_from FOREIGN KEY (from_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_request_to FOREIGN KEY (to_id) REFERENCES users(id) ON DELETE CASCADE
);
