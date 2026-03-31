ALTER TABLE "user"
    DROP COLUMN password;

ALTER TABLE "user"
    ADD COLUMN keycloak_user_id VARCHAR(64) NOT NULL;

ALTER TABLE "user"
    ADD CONSTRAINT uk_user_keycloak_user_id UNIQUE (keycloak_user_id);