package auth.application;

import java.util.Optional;

/** Port vers le module player : trouve un joueur par courriel (sans tenir compte des majuscules). */
public interface PlayerCredentialsGateway {
    Optional<PlayerCredentials> findByEmail(String email);
}
