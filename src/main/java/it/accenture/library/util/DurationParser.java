package it.accenture.library.util;

/**
 * Parser per durate testuali in formato {@code HH:MM:SS} o {@code MM:SS}.
 *
 * <p>Input non validi o {@code null} restituiscono {@code 0}.</p>
 */
public final class DurationParser {

    private DurationParser() {
    }

    /**
     * Converte una stringa durata in secondi totali.
     *
     * @param duration stringa in formato {@code HH:MM:SS} o {@code MM:SS}
     * @return secondi totali, oppure {@code 0} se il formato non è valido
     */
    public static int toSeconds(String duration) {
        if (duration == null || duration.isBlank()) {
            return 0;
        }
        String[] parts = duration.trim().split(":");
        try {
            if (parts.length == 3) {
                int hours = Integer.parseInt(parts[0]);
                int minutes = Integer.parseInt(parts[1]);
                int seconds = Integer.parseInt(parts[2]);
                return hours * 3600 + minutes * 60 + seconds;
            } else if (parts.length == 2) {
                int minutes = Integer.parseInt(parts[0]);
                int seconds = Integer.parseInt(parts[1]);
                return minutes * 60 + seconds;
            }
        } catch (NumberFormatException e) {
            return 0;
        }
        return 0;
    }
}
