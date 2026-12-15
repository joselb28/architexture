package auth.application;

import java.util.Optional;

public interface TokenStore {
    String issue(String playerId);
    Optional<String> playerIdOf(String token);
}
