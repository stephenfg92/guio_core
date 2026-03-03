package org.guio.data;

public record REmailAddress(String address) {
    private static final java.util.regex.Pattern EMAIL_PATTERN =
        java.util.regex.Pattern.compile(
            "^[a-zA-Z0-9._%+\\-]+@[a-zA-Z0-9.\\-]+\\.[a-zA-Z]{2,}$"
        );

    public REmailAddress {
        if (address == null || address.isBlank()) {
            throw new IllegalArgumentException("Endereço de email não pode ser nulo ou vazio");
        }

        if (!EMAIL_PATTERN.matcher(address).matches()) {
            throw new IllegalArgumentException("Endereço de email inválido: " + address);
        }
    }

    @Override
    public String toString() {
        return address;
    }
}