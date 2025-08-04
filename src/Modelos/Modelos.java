package Modelos;

import java.util.Map;

public record Modelos(String base_code,
                     Map<String, Double> conversion_rates,
                     String result) {
}
