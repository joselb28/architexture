package shared.domain;

/** Erreur métier unique : le code (ex. LOBBY_FULL) et le type décident de la réponse HTTP côté API. */
public class DomainException extends RuntimeException {
    public enum Kind { BAD_REQUEST, UNAUTHORIZED, FORBIDDEN, NOT_FOUND, CONFLICT, UNPROCESSABLE }

    private final Kind kind;
    private final String code;

    public DomainException(Kind kind, String code, String description) {
        super(description);
        this.kind = kind;
        this.code = code;
    }

    public Kind kind() { return kind; }
    public String code() { return code; }

    public static DomainException badRequest(String code, String d) { return new DomainException(Kind.BAD_REQUEST, code, d); }
    public static DomainException unauthorized(String code, String d) { return new DomainException(Kind.UNAUTHORIZED, code, d); }
    public static DomainException forbidden(String code, String d) { return new DomainException(Kind.FORBIDDEN, code, d); }
    public static DomainException notFound(String code, String d) { return new DomainException(Kind.NOT_FOUND, code, d); }
    public static DomainException conflict(String code, String d) { return new DomainException(Kind.CONFLICT, code, d); }
    public static DomainException unprocessable(String code, String d) { return new DomainException(Kind.UNPROCESSABLE, code, d); }
}
