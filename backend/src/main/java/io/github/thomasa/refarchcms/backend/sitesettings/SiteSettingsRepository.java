package io.github.thomasa.refarchcms.backend.sitesettings;

import jakarta.persistence.LockModeType;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface SiteSettingsRepository extends CrudRepository<SiteSettings, UUID> {

    /// Locks the singleton settings row so two wizard submits cannot both install.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select settings from SiteSettings settings where settings.id = :id")
    Optional<SiteSettings> findLockedById(@Param("id") UUID id);
}
