-- Existing CMS databases already have local profiles from staff login.
-- Keep those installs locked so first-run setup cannot create another admin.
update site_settings
set installed = true,
    site_title = coalesce(site_title, 'RefArch CMS'),
    locale = coalesce(locale, 'en'),
    deployment_profile = coalesce(deployment_profile, 'PUBLIC'),
    theme_id = coalesce(theme_id, 'starter'),
    installed_at = coalesce(installed_at, current_timestamp)
where id = 'aaaaaaaa-bbbb-cccc-dddd-eeeeeeeeeeee'
  and installed = false
  and exists (select 1 from user_profile);
