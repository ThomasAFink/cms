package io.github.thomasa.refarchcms.backend.setup;

import io.github.thomasa.refarchcms.backend.setup.dto.SetupRequestDTO;
import io.github.thomasa.refarchcms.backend.setup.dto.SetupStatusResponseDTO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/// Public first-run setup API. The wizard is available only while the CMS is uninstalled.
@RestController
@RequiredArgsConstructor
@RequestMapping(value = "/public", produces = MediaType.APPLICATION_JSON_VALUE)
public class SetupController {

    private final SetupService setupService;

    /// Returns whether first-run setup is complete and the bundled starter themes.
    @GetMapping("/setup")
    @ResponseStatus(HttpStatus.OK)
    public SetupStatusResponseDTO getSetupStatus() {
        return setupService.getStatus();
    }

    /// Completes first-run setup, creates the Keycloak admin, and locks the wizard.
    @PostMapping("/setup")
    public ResponseEntity<SetupStatusResponseDTO> completeSetup(@Valid @RequestBody final SetupRequestDTO request,
            final BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return ResponseEntity.badRequest().build();
        }
        return ResponseEntity.ok(setupService.complete(request));
    }
}
