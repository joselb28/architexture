package hero.application;

import java.util.List;
import java.util.Optional;

/** Port vers le module Game (stories P1/P2) : seules les parties EN COURS sont retournées. */
public interface GameGateway {
    Optional<ActiveGame> findActiveGameOf(String heroId);

    void finishGame(String gameId, String winnerHeroId);

    record ActiveGame(String id, List<String> heroIds) { }
}
