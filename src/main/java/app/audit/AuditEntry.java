package app.audit;

import java.time.Instant;

/**
 * Immutable audit log entry.
 */
public final class AuditEntry {

    private final String timestamp;
    private final String user;
    private final String action;
    private final String address;
    private final Integer score;
    private final String result;
    private final boolean immutable;

    private AuditEntry(Builder builder) {
        this.timestamp = builder.timestamp;
        this.user = builder.user;
        this.action = builder.action;
        this.address = builder.address;
        this.score = builder.score;
        this.result = builder.result;
        this.immutable = true; // Always immutable
    }

    public String getTimestamp() {
        return timestamp;
    }

    public String getUser() {
        return user;
    }

    public String getAction() {
        return action;
    }

    public String getAddress() {
        return address;
    }

    public Integer getScore() {
        return score;
    }

    public String getResult() {
        return result;
    }

    public boolean isImmutable() {
        return immutable;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private String timestamp;
        private String user;
        private String action;
        private String address;
        private Integer score;
        private String result;

        private Builder() {
            this.timestamp = Instant.now().toString();
        }

        public Builder user(String user) {
            this.user = user;
            return this;
        }

        public Builder action(String action) {
            this.action = action;
            return this;
        }

        public Builder address(String address) {
            this.address = address;
            return this;
        }

        public Builder score(Integer score) {
            this.score = score;
            return this;
        }

        public Builder result(String result) {
            this.result = result;
            return this;
        }

        public AuditEntry build() {
            return new AuditEntry(this);
        }
    }
}
