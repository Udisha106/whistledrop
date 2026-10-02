package whistledrop.service;

import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import whistledrop.dto.CreateModeratorRequest;
import whistledrop.dto.ModeratorView;
import whistledrop.exception.DuplicateModeratorException;
import whistledrop.model.Moderator;
import whistledrop.repository.ModeratorRepository;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final ModeratorRepository moderators;
    private final PasswordEncoder encoder;

    public ModeratorView createModerator(CreateModeratorRequest req) {
        String email = req.email().trim().toLowerCase();
        if (moderators.findByEmail(email).isPresent()) {
            throw new DuplicateModeratorException();
        }
        Moderator m = new Moderator();
        m.setEmail(email);
        m.setPasswordHash(encoder.encode(req.password()));
        m.setRole(req.role());
        m = moderators.save(m);
        return new ModeratorView(m.getId(), m.getEmail(), m.getRole());
    }
}