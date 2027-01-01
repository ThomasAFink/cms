truncate the_entity;

INSERT INTO the_entity (text_attribute, id) VALUES
('Alpha', '123e4567-e89b-12d3-a456-426614174000'),
('Bravo', '123e4567-e89b-12d3-a456-426614174001'),
('Charlie', '123e4567-e89b-12d3-a456-426614174002'),
('Delta', '123e4567-e89b-12d3-a456-426614174003'),
('Echo', '123e4567-e89b-12d3-a456-426614174004');

-- Local development already has Keycloak users, so skip the first-run wizard.
update site_settings
set installed = true,
    site_title = 'RefArch CMS',
    locale = 'en',
    deployment_profile = 'PUBLIC',
    theme_id = 'starter',
    installed_at = current_timestamp
where id = 'aaaaaaaa-bbbb-cccc-dddd-eeeeeeeeeeee';
