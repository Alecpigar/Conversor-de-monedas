package conection;

import Modelos.Modelos;
import java.util.Optional;

public class ConversorDeMonedas {

    public static Optional<Double> calcularTasa(Modelos apiData, String monedaOrigen, String monedaDestino){
        var rates = apiData.conversion_rates();

    if (rates.containsKey(monedaOrigen) &&  rates.containsKey(monedaDestino)) {
        double tasaOrigen       = rates.get(monedaOrigen);
        double tasaDestino      = rates.get(monedaDestino);
        double tasaConversion   = tasaDestino / tasaOrigen;
        return Optional.of(tasaConversion);
        }
        return Optional.empty();
    }

}
