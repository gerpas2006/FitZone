package es.safareyes.fitzone.segurity.password;

import org.springframework.stereotype.Component;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Genera contraseñas aleatorias para los socios nuevos.
 *
 * Usa SecureRandom (aleatorio criptográficamente seguro), no Random ni Math.random,
 * que son predecibles. La contraseña siempre tiene al menos una mayúscula, una minúscula,
 * un número y un símbolo. Se quitan los caracteres que se confunden al leerlos
 * (O/0, l/1/I) porque el socio la va a copiar desde un correo.
 */
@Component
public class GeneradorPassword {

    private static final String MAYUSCULAS = "ABCDEFGHJKLMNPQRSTUVWXYZ";
    private static final String MINUSCULAS = "abcdefghijkmnpqrstuvwxyz";
    private static final String NUMEROS = "23456789";
    private static final String SIMBOLOS = "!@#$%*?";
    private static final String TODOS = MAYUSCULAS + MINUSCULAS + NUMEROS + SIMBOLOS;

    /** Longitud de la contraseña (el registro exige un mínimo de 8). */
    private static final int LONGITUD = 12;

    private final SecureRandom random = new SecureRandom();

    public String generar() {
        List<Character> caracteres = new ArrayList<>(LONGITUD);

        // Uno de cada tipo para asegurar que la contraseña es variada
        caracteres.add(aleatorio(MAYUSCULAS));
        caracteres.add(aleatorio(MINUSCULAS));
        caracteres.add(aleatorio(NUMEROS));
        caracteres.add(aleatorio(SIMBOLOS));

        // El resto, de cualquier tipo
        while (caracteres.size() < LONGITUD) {
            caracteres.add(aleatorio(TODOS));
        }

        // Se mezclan para que los cuatro primeros no estén siempre en el mismo orden
        Collections.shuffle(caracteres, random);

        StringBuilder password = new StringBuilder(LONGITUD);
        caracteres.forEach(password::append);
        return password.toString();
    }

    private char aleatorio(String alfabeto) {
        return alfabeto.charAt(random.nextInt(alfabeto.length()));
    }
}
