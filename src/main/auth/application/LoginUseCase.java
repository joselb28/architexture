package auth.application;

import shared.domain.DomainException;

import java.util.Locale;

public class LoginUseCase {
    private final PlayerCredentialsGateway players;
    private final PasswordVerifier verifier;
    private final TokenStore tokens;

    public LoginUseCase(PlayerCredentialsGateway players, PasswordVerifier verifier, TokenStore tokens) {
        this.players = players;
        this.verifier = verifier;
        this.tokens = tokens;
    }

    public LoginOutput execute(LoginCommand command) {
        if (isBlank(command.email()) || isBlank(command.password())) {
            throw DomainException.badRequest("INVALID_REQUEST", "Le courriel et le mot de passe sont obligatoires.");
        }
        String email = command.email().trim().toLowerCase(Locale.ROOT);
        PlayerCredentials credentials = players.findByEmail(email).orElse(null);
        // Même erreur dans les deux cas : on ne révèle jamais qu'un compte existe.
        if (credentials == null || !verifier.matches(credentials.passwordHash(), command.password())) {
            throw DomainException.unauthorized("INVALID_CREDENTIALS", "Courriel ou mot de passe invalide.");
        }
        return new LoginOutput(credentials.playerId(), tokens.issue(credentials.playerId()));
    }

    private static boolean isBlank(String s) { return s == null || s.isBlank(); }
}
