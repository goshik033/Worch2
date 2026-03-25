CREATE TABLE "user"
(
    id         UUID PRIMARY KEY,
    phone      VARCHAR(20)              NOT NULL UNIQUE,
    login      VARCHAR(50)              NOT NULL UNIQUE,
    password   VARCHAR(255)             NOT NULL,
    email      VARCHAR(255)             NOT NULL UNIQUE,
    first_name VARCHAR(50)              NOT NULL,
    last_name  VARCHAR(50)              NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE channel
(
    id             UUID PRIMARY KEY,
    name           VARCHAR(100)             NOT NULL,
    description    VARCHAR(1000),
    owner_id       UUID                     NOT NULL,
    is_private     BOOLEAN                  NOT NULL DEFAULT FALSE,
    password       VARCHAR(255),
    age_restricted BOOLEAN                  NOT NULL DEFAULT FALSE,
    created_at     TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at     TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_channel_owner FOREIGN KEY (owner_id) REFERENCES "user" (id)
);

CREATE TABLE "group"
(
    id         UUID PRIMARY KEY,
    name       VARCHAR(100)             NOT NULL,
    owner_id   UUID                     NOT NULL,
    parent_id  UUID,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_group_owner FOREIGN KEY (owner_id) REFERENCES "user" (id),
    Constraint fk_group_parent FOREIGN KEY (parent_id) REFERENCES "group" (id)
);

CREATE TABLE group_user
(
    id       UUID PRIMARY KEY,
    group_id UUID NOT NULL,
    user_id  UUID NOT NULL,

    CONSTRAINT fk_group_user_group FOREIGN KEY (group_id) REFERENCES "group" (id),
    CONSTRAINT fk_group_user_user FOREIGN KEY (user_id) REFERENCES "user" (id),
    Constraint uk_group_user UNIQUE (group_id, user_id)
);

CREATE TABLE choice
(
    id          UUID PRIMARY KEY,
    creator_id  UUID                     NOT NULL,
    channel_id  UUID,
    title       VARCHAR(300)             NOT NULL,
    description VARCHAR(1000),
    image_url   VARCHAR(1000),
    is_personal BOOLEAN                  NOT NULL DEFAULT FALSE,
    status      VARCHAR(20)              NOT NULL,
    deadline    TIMESTAMP WITH TIME ZONE,
    created_at  TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_choice_creator FOREIGN KEY (creator_id) REFERENCES "user" (id),
    CONSTRAINT fk_choice_channel FOREIGN KEY (channel_id) REFERENCES channel (id)
);
CREATE TABLE choice_option
(
    id        UUID PRIMARY KEY,
    choice_id UUID          NOT NULL,
    text      VARCHAR(1000) NOT NULL,
    position  INT           NOT NULL,

    CONSTRAINT fk_choice_option_choice FOREIGN KEY (choice_id) REFERENCES choice (id),
    CONSTRAINT uk_choice_position UNIQUE (choice_id, position),
    CONSTRAINT chk_position CHECK (position > 0)
);

CREATE TABLE vote
(
    id        UUID PRIMARY KEY,
    choice_id UUID                     NOT NULL,
    option_id UUID                     NOT NULL,
    user_id   UUID                     NOT NULL,
    voted_at  TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_vote_choice FOREIGN KEY (choice_id) REFERENCES choice (id),
    CONSTRAINT fk_vote_option FOREIGN KEY (option_id) REFERENCES choice_option (id),
    CONSTRAINT fk_vote_user FOREIGN KEY (user_id) REFERENCES "user" (id),
    Constraint uk_choice_user UNIQUE (choice_id, user_id)
);

CREATE TABLE expert_application
(
    id           UUID PRIMARY KEY,
    user_id      UUID                     NOT NULL,
    motivation   VARCHAR(2000)            NOT NULL,
    status       VARCHAR(20)              NOT NULL,
    submitted_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_expert_application_user FOREIGN KEY (user_id) REFERENCES "user" (id),
    CONSTRAINT chk_status CHECK (status IN ('NEW', 'IN_PROGRESS', 'APPROVED', 'REJECTED'))
);

CREATE TABLE expert_profile
(
    id           UUID PRIMARY KEY,
    user_id      UUID           NOT NULL UNIQUE,
    is_incognito BOOLEAN        NOT NULL DEFAULT FALSE,
    price        NUMERIC(10, 2) NOT NULL,
    rating       NUMERIC(3, 2)  NOT NULL,

    CONSTRAINT fk_expert_profile_user FOREIGN KEY (user_id) REFERENCES "user" (id),
    CONSTRAINT chk_price CHECK (price > 0),
    CONSTRAINT chk_rating CHECK (rating >= 0 AND rating <= 5)
);

CREATE TABLE stack
(
    id           UUID PRIMARY KEY,
    title        VARCHAR(300)             NOT NULL,
    description  VARCHAR(2000)            NOT NULL,
    creator_id   UUID                     NOT NULL,
    channel_id   UUID                     NOT NULL,
    is_quiz      BOOLEAN                  NOT NULL DEFAULT FALSE,
    is_published BOOLEAN                  NOT NULL DEFAULT FALSE,
    created_at   TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_stack_creator FOREIGN KEY (creator_id) REFERENCES "user" (id),
    CONSTRAINT fk_stack_channel FOREIGN KEY (channel_id) REFERENCES channel (id)
);

CREATE TABLE stack_item
(
    id        UUID PRIMARY KEY,
    stack_id  UUID NOT NULL,
    choice_id UUID NOT NULL,
    position  INT  NOT NULL,

    CONSTRAINT fk_stack_item_stack FOREIGN KEY (stack_id) REFERENCES stack (id),
    CONSTRAINT fk_stack_item_choice FOREIGN KEY (choice_id) REFERENCES choice (id),
    CONSTRAINT chk_position CHECK (position > 0),
    CONSTRAINT uk_stack_position UNIQUE (stack_id, position),
    CONSTRAINT uk_stack_choice UNIQUE (stack_id, choice_id)
);

CREATE TABLE role
(
    id   UUID PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    code VARCHAR(50)  NOT NULL,

    CONSTRAINT uk_role_code UNIQUE (code)
);

CREATE TABLE channel_user
(
    id         UUID PRIMARY KEY,
    channel_id UUID NOT NULL,
    user_id    UUID NOT NULL,
    role_id    UUID NOT NULL,

    CONSTRAINT fk_channel_user_channel FOREIGN KEY (channel_id) REFERENCES channel (id),
    CONSTRAINT fk_channel_user_user FOREIGN KEY (user_id) REFERENCES "user" (id),
    CONSTRAINT fk_channel_user_role FOREIGN KEY (role_id) REFERENCES role (id),
    CONSTRAINT uk_channel_user UNIQUE (channel_id, user_id)
);
CREATE TABLE payment
(
    id             UUID PRIMARY KEY,
    amount         NUMERIC(19, 2)         NOT NULL,
    currency       VARCHAR(3)             NOT NULL,
    status         VARCHAR(30)            NOT NULL,
    description    VARCHAR(1000),
    client_email   VARCHAR(255)           NOT NULL,
    metadata       JSONB,
    created_at     TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at     TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    paid_at        TIMESTAMP WITH TIME ZONE,
    cancelled_at   TIMESTAMP WITH TIME ZONE,

    CONSTRAINT chk_payment_amount
        CHECK (amount > 0),

    CONSTRAINT chk_payment_status
        CHECK (status IN ('PENDING', 'AWAITING_CONFIRMATION', 'PAID', 'CANCELLED'))
);
