package whistledrop.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import whistledrop.model.Moderator;
import whistledrop.model.Role;
import whistledrop.repository.ModeratorRepository;

@Slf4j
@Component
public class ModeratorSeeder implements ApplicationRunner {

    private final ModeratorRepository moderators;
    private final PasswordEncoder encoder;
    private final String email;
    private final String password;

    public ModeratorSeeder(ModeratorRepository moderators, PasswordEncoder encoder,
                           @Value("${app.seed.moderator-email:}") String email,
                           @Value("${app.seed.moderator-password:}") String password) {
        this.moderators = moderators;
        this.encoder = encoder;
        this.email = email;
        this.password = password;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (email.isBlank() || password.isBlank()) {
            return;
        }
        String normalized = email.trim().toLowerCase();
        if (moderators.findByEmail(normalized).isPresent()) {
            return;
        }
        Moderator m = new Moderator();
        m.setEmail(normalized);
        m.setPasswordHash(encoder.encode(password));
        m.setRole(Role.ADMIN);
        moderators.save(m);
        log.info("Seeded initial admin account");
    }
}