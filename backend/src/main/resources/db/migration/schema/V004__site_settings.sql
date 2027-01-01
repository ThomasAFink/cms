create table site_settings (
    installed boolean not null,
    site_title varchar(255),
    locale varchar(16),
    deployment_profile varchar(16),
    theme_id varchar(64),
    installed_at timestamp with time zone,
    id uuid not null,
    primary key (id)
);

insert into site_settings (id, installed)
values ('aaaaaaaa-bbbb-cccc-dddd-eeeeeeeeeeee', false);
