package com.prode.tetrapak.dto.partido;

import java.util.Map;

/**
 * Mapea nombre de selección → código FIFA 3 letras.
 * Busca primero por nombre en español, luego por nombre original en inglés.
 */
public class CodigoEquipoMapper {

    private static final Map<String, String> CODIGOS = Map.ofEntries(
        // América del Norte y Central
        Map.entry("Estados Unidos",     "USA"),
        Map.entry("USA",                "USA"),
        Map.entry("United States",      "USA"),
        Map.entry("México",             "MEX"),
        Map.entry("Mexico",             "MEX"),
        Map.entry("Canadá",             "CAN"),
        Map.entry("Canada",             "CAN"),
        Map.entry("Costa Rica",         "CRC"),
        Map.entry("Honduras",           "HON"),
        Map.entry("Panamá",             "PAN"),
        Map.entry("Panama",             "PAN"),
        Map.entry("Jamaica",            "JAM"),
        Map.entry("Haití",              "HAI"),
        Map.entry("Haiti",              "HAI"),
        Map.entry("Trinidad y Tobago",  "TRI"),
        Map.entry("Trinidad and Tobago","TRI"),
        Map.entry("Curazao",            "CUW"),
        Map.entry("Curaçao",            "CUW"),

        // América del Sur
        Map.entry("Brasil",             "BRA"),
        Map.entry("Brazil",             "BRA"),
        Map.entry("Argentina",          "ARG"),
        Map.entry("Uruguay",            "URU"),
        Map.entry("Colombia",           "COL"),
        Map.entry("Chile",              "CHI"),
        Map.entry("Perú",               "PER"),
        Map.entry("Peru",               "PER"),
        Map.entry("Ecuador",            "ECU"),
        Map.entry("Bolivia",            "BOL"),
        Map.entry("Venezuela",          "VEN"),
        Map.entry("Paraguay",           "PAR"),

        // Europa
        Map.entry("Francia",            "FRA"),
        Map.entry("France",             "FRA"),
        Map.entry("España",             "ESP"),
        Map.entry("Spain",              "ESP"),
        Map.entry("Alemania",           "GER"),
        Map.entry("Germany",            "GER"),
        Map.entry("Inglaterra",         "ENG"),
        Map.entry("England",            "ENG"),
        Map.entry("Portugal",           "POR"),
        Map.entry("Países Bajos",       "NED"),
        Map.entry("Netherlands",        "NED"),
        Map.entry("Bélgica",            "BEL"),
        Map.entry("Belgium",            "BEL"),
        Map.entry("Italia",             "ITA"),
        Map.entry("Italy",              "ITA"),
        Map.entry("Croacia",            "CRO"),
        Map.entry("Croatia",            "CRO"),
        Map.entry("Dinamarca",          "DEN"),
        Map.entry("Denmark",            "DEN"),
        Map.entry("Suiza",              "SUI"),
        Map.entry("Switzerland",        "SUI"),
        Map.entry("Polonia",            "POL"),
        Map.entry("Poland",             "POL"),
        Map.entry("Suecia",             "SWE"),
        Map.entry("Sweden",             "SWE"),
        Map.entry("Noruega",            "NOR"),
        Map.entry("Norway",             "NOR"),
        Map.entry("Escocia",            "SCO"),
        Map.entry("Scotland",           "SCO"),
        Map.entry("Gales",              "WAL"),
        Map.entry("Wales",              "WAL"),
        Map.entry("Austria",            "AUT"),
        Map.entry("Hungría",            "HUN"),
        Map.entry("Hungary",            "HUN"),
        Map.entry("República Checa",    "CZE"),
        Map.entry("Czech Republic",     "CZE"),
        Map.entry("Eslovaquia",         "SVK"),
        Map.entry("Slovakia",           "SVK"),
        Map.entry("Serbia",             "SRB"),
        Map.entry("Grecia",             "GRE"),
        Map.entry("Greece",             "GRE"),
        Map.entry("Turquía",            "TUR"),
        Map.entry("Turkey",             "TUR"),
        Map.entry("Ucrania",            "UKR"),
        Map.entry("Ukraine",            "UKR"),
        Map.entry("Georgia",            "GEO"),
        Map.entry("Macedonia del Norte","MKD"),

        // África
        Map.entry("Marruecos",          "MAR"),
        Map.entry("Morocco",            "MAR"),
        Map.entry("Túnez",              "TUN"),
        Map.entry("Tunisia",            "TUN"),
        Map.entry("Argelia",            "ALG"),
        Map.entry("Algeria",            "ALG"),
        Map.entry("Egipto",             "EGY"),
        Map.entry("Egypt",              "EGY"),
        Map.entry("Nigeria",            "NGA"),
        Map.entry("Ghana",              "GHA"),
        Map.entry("Senegal",            "SEN"),
        Map.entry("Camerún",            "CMR"),
        Map.entry("Cameroon",           "CMR"),
        Map.entry("Costa de Marfil",    "CIV"),
        Map.entry("Ivory Coast",        "CIV"),
        Map.entry("Sudáfrica",          "RSA"),
        Map.entry("South Africa",       "RSA"),
        Map.entry("Cabo Verde",         "CPV"),
        Map.entry("Cape Verde Islands", "CPV"),

        // Asia y Oceanía
        Map.entry("Arabia Saudita",     "KSA"),
        Map.entry("Saudi Arabia",       "KSA"),
        Map.entry("Japón",              "JPN"),
        Map.entry("Japan",              "JPN"),
        Map.entry("Corea del Sur",      "KOR"),
        Map.entry("South Korea",        "KOR"),
        Map.entry("Irán",               "IRN"),
        Map.entry("Iran",               "IRN"),
        Map.entry("Australia",          "AUS"),
        Map.entry("Nueva Zelanda",      "NZL"),
        Map.entry("New Zealand",        "NZL"),
        Map.entry("Qatar",              "QAT"),
        Map.entry("Jordania",           "JOR"),
        Map.entry("Jordan",             "JOR"),
        Map.entry("Uzbekistán",         "UZB"),
        Map.entry("Uzbekistan",         "UZB")
    );

    public static String obtenerCodigo(String nombreEs, String nombreEn) {
        if (nombreEs != null && CODIGOS.containsKey(nombreEs)) return CODIGOS.get(nombreEs);
        if (nombreEn != null && CODIGOS.containsKey(nombreEn)) return CODIGOS.get(nombreEn);
        // Fallback: primeras 3 letras en mayúscula
        String nombre = nombreEs != null ? nombreEs : (nombreEn != null ? nombreEn : "???");
        return nombre.substring(0, Math.min(3, nombre.length())).toUpperCase();
    }
}
