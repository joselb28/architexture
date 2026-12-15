package auth.application;

/** Vérifie un mot de passe saisi contre un hachage Argon2 ; ne compare jamais en clair. */
public interface PasswordVerifier {
    boolean matches(String passwordHash, String rawPassword);
}
