package io.github.thomasa.refarchcms.backend.userprofile;

import io.github.thomasa.refarchcms.backend.common.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

/// Local CMS profile for a Keycloak subject.
@Entity
@Table(name = "user_profile")
@Getter
@Setter
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
public class UserProfile extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Column(name = "keycloak_subject", nullable = false, unique = true, length = 255)
    @NotNull @Size(min = 1, max = 255) private String keycloakSubject;

    @Column(nullable = false)
    @NotNull @Size(min = 1, max = 255) private String username;

    @Column
    @Size(max = 255) private String email;

    @Column(name = "display_name")
    @Size(max = 255) private String displayName;
}
