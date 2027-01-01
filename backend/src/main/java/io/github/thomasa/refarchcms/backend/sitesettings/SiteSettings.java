package io.github.thomasa.refarchcms.backend.sitesettings;

import io.github.thomasa.refarchcms.backend.common.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import java.time.Instant;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

/// Singleton CMS install settings written by first-run setup.
@Entity
@Table(name = "site_settings")
@Getter
@Setter
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
public class SiteSettings extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Column(nullable = false)
    private boolean installed;

    @Column(name = "site_title")
    private String siteTitle;

    @Column
    private String locale;

    @Enumerated(EnumType.STRING)
    @Column(name = "deployment_profile")
    private DeploymentProfile deploymentProfile;

    @Column(name = "theme_id")
    private String themeId;

    @Column(name = "installed_at")
    private Instant installedAt;

    @Override
    public boolean canEqual(final Object other) {
        return other instanceof SiteSettings;
    }
}
