package io.github.thomasa.refarchcms.backend.security;

/// Each possible authority in this project is represented by a constant in this class.
///
/// The constants are used within the [org.springframework.stereotype.Controller] or
/// [org.springframework.stereotype.Service] classes in the method security annotations (e.g.
/// [org.springframework.security.access.prepost.PreAuthorize]).
@SuppressWarnings("PMD.DataClass")
public final class Authorities {
    public static final String ROLE_ADMIN = "admin";
    public static final String ROLE_EDITOR = "editor";
    public static final String ROLE_AUTHOR = "author";
    public static final String ROLE_CONTRIBUTOR = "contributor";
    public static final String ROLE_READER = "reader";

    public static final String HAS_CMS_ROLE = "hasAnyRole('admin', 'editor', 'author', 'contributor', 'reader')";
    public static final String HAS_STAFF_ROLE = "hasAnyRole('admin', 'editor', 'author', 'contributor')";

    // Sample RefArch entity kept until CMS content APIs replace it
    public static final String THEENTITY_GET = HAS_CMS_ROLE;
    public static final String THEENTITY_GET_ALL = HAS_CMS_ROLE;
    public static final String THEENTITY_CREATE = "hasAnyRole('admin', 'editor')";
    public static final String THEENTITY_UPDATE = "hasAnyRole('admin', 'editor')";
    public static final String THEENTITY_DELETE = "hasAnyRole('admin', 'editor')";

    public static final String PROFILE_READ = HAS_CMS_ROLE;
    public static final String PROFILE_STAFF = HAS_STAFF_ROLE;
    public static final String DASHBOARD_READ = HAS_STAFF_ROLE;

    private Authorities() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }
}
