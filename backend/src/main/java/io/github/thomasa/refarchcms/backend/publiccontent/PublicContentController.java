package io.github.thomasa.refarchcms.backend.publiccontent;

import java.util.List;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/// Public read API for published content. Pages and posts land here later.
@RestController
@RequestMapping(value = "/public", produces = MediaType.APPLICATION_JSON_VALUE)
public class PublicContentController {

    @GetMapping("/pages")
    public List<Object> getPublishedPages() {
        return List.of();
    }
}
