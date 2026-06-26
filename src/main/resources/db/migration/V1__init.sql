CREATE TABLE notifications (
    id         BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    message_id VARCHAR(36)  NOT NULL,
    channel    VARCHAR(20)  NOT NULL,
    recipient  VARCHAR(255) NOT NULL,
    subject    VARCHAR(255),
    body       TEXT         NOT NULL,
    status     VARCHAR(20)  NOT NULL,
    attempts   INT          NOT NULL DEFAULT 0,
    last_error VARCHAR(1000),
    created_at TIMESTAMP    NOT NULL DEFAULT now(),
    updated_at TIMESTAMP    NOT NULL DEFAULT now(),
    CONSTRAINT uk_notifications_message_id UNIQUE (message_id)
);

CREATE INDEX idx_notifications_status ON notifications (status);
CREATE INDEX idx_notifications_channel ON notifications (channel);
