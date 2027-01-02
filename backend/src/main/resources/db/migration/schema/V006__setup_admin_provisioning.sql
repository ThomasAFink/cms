create table setup_admin_provisioning (
    username varchar(255) not null,
    nonce varchar(64) not null,
    primary key (username)
);
