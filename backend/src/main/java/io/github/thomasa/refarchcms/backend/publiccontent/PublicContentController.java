package io.github.thomasa.refarchcms.backend.publiccontent;

import io.github.thomasa.refarchcms.backend.publiccontent.dto.PublishedPageResponseDTO;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/// Public read API for published content. Pages and posts land here later.
@RestController
@RequestMapping(value = "/public", produces = MediaType.APPLICATION_JSON_VALUE)
public class PublicContentController {

    /// List published pages. Returns an empty list until pages are stored.
    ///
    /// @return published page summaries
    @GetMapping("/pages")
    @ResponseStatus(HttpStatus.OK)
    public List<PublishedPageResponseDTO> getPublishedPages() {
        return List.of();
    }
}
