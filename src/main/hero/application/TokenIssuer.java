package player.application;

import player.domain.PlayerId;

public interface TokenIssuer {
    String issueToken(PlayerId playerId);
}
