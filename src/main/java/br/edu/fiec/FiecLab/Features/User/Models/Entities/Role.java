package br.edu.fiec.FiecLab.Features.User.Models.Entities;

/**
 * Papéis do sistema. O nome do enum é o valor gravado no Mongo (campo "position")
 * e enviado no JWT (claim "role").
 */
public enum Role {
    ROLE_SUPER_ADMIN("ROLE_SUPER_ADMIN"),
    ROLE_ADMIN("ROLE_ADMIN"),
    CLIENTE("ROLE_CLIENTE");

    // authority usada pelo Spring Security (hasRole("SUPER_ADMIN"), hasRole("ADMIN"), hasRole("CLIENTE"))
    private final String authority;

    Role(String authority) {
        this.authority = authority;
    }

    public String getAuthority() {
        return authority;
    }

    /** ROLE_ADMIN e ROLE_SUPER_ADMIN têm acesso às funções de administrador. */
    public boolean isAdmin() {
        return this == ROLE_ADMIN || this == ROLE_SUPER_ADMIN;
    }

    /**
     * Converte o texto gravado no banco/CSV para o enum. Aceita os nomes atuais
     * e os antigos ("SUADMIN", "ADMIN", "SUPER_ADMIN", "ROLE_CLIENTE"), assim
     * usuários gravados antes da mudança continuam conseguindo entrar.
     */
    public static Role from(String value) {
        if (value == null || value.isBlank()) {
            return CLIENTE;
        }
        String normalized = value.trim().toUpperCase().replaceFirst("^ROLE_", "");
        switch (normalized) {
            case "SUPER_ADMIN":
            case "SUADMIN":
                return ROLE_SUPER_ADMIN;
            case "ADMIN":
                return ROLE_ADMIN;
            case "CLIENTE":
                return CLIENTE;
            default:
                throw new IllegalArgumentException("Papel inválido: " + value
                        + " (use ROLE_SUPER_ADMIN, ROLE_ADMIN ou CLIENTE)");
        }
    }
}
