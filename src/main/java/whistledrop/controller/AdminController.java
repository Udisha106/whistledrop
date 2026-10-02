package whistledrop.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import whistledrop.dto.CreateModeratorRequest;
import whistledrop.dto.ModeratorView;
import whistledrop.service.AdminService;

@RestController
@RequestMapping("/api/admin/moderators")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService service;

    @PostMapping
    public ResponseEntity<ModeratorView> create(@Valid @RequestBody CreateModeratorRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.createModerator(req));
    }
}