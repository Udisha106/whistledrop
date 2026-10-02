package whistledrop.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import whistledrop.dto.LoginRequest;
import whistledrop.dto.LoginResponse;
import whistledrop.exception.InvalidCredentialsException;
import whistledrop.model.Moderator;
import whistledrop.repository.ModeratorRepository;
import whistledrop.security.JwtService;

@Service
public class AuthService {

    private final ModeratorRepository moderators;
    private final PasswordEncoder encoder;
    private final JwtService jwtService;

    // A real bcrypt hash, generated once at startup. It is compared against when the
    // email doesn't exist, so response time doesn't reveal which emails are registered.
    private final String dummyHash;

    public AuthService(ModeratorRepository moderators, PasswordEncoder encoder, JwtService jwtService) {
        this.moderators = moderators;
        this.encoder = encoder;
        this.jwtService = jwtService;
        this.dummyHash = encoder.encode("not-a-real-password");
    }

    public LoginResponse login(LoginRequest req) {
        Moderator m = moderators.findByEmail(req.email().trim().toLowerCase()).orElse(null);

        boolean ok = encoder.matches(req.password(), m != null ? m.getPasswordHash() : dummyHash);
        if (m == null || !ok) {
            throw new InvalidCredentialsException();
        }
        return new LoginResponse(jwtService.generateToken(m), "Bearer", jwtService.getExpirationMinutes());
    }
}