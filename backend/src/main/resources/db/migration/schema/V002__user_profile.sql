create table user_profile (
    keycloak_subject varchar(64) not null,
    username varchar(255) not null,
    email varchar(255),
    display_name varchar(255),
    id uuid not null,
    primary key (id),
    constraint uk_user_profile_keycloak_subject unique (keycloak_subject)
);
