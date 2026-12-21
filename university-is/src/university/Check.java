package university;

/** Проверки вводимых значений. */
final class Check {
    private Check() { }

    static String text(String value, String field) {
        if (value == null || value.isBlank()) throw new IllegalArgumentException("Не заполнено поле: " + field);
        return value.strip();
    }

    static String email(String value) {
        String email = text(value, "e-mail");
        if (!email.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+"))
            throw new IllegalArgumentException("Неверный адрес электронной почты: " + email);
        return email;
    }
}
