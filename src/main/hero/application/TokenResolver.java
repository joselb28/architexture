package player.application;

import java.util.Optional;
import player.domain.PlayerId;

public interface TokenResolver {
    Optional<PlayerId> resolvePlayerId(String token);
}
