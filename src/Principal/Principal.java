package Principal;

import Modelos.Modelos;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.google.gson.reflect.TypeToken;
import conection.ConversorDeMonedas;
import conection.PrincipalConBusqueda;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.Type;
import java.time.LocalDateTime;
import java.util.*;


public class Principal {

    private static final Scanner scanner = new Scanner(System.in);
    private static final String API_KEY = "e88814e5b9c6fa8915695552";
    private static final String NOMBRE_ARCHIVO_HISTORIAL = "historial_conversor.json";

    public static void main(String[] args) {

        if (API_KEY.isBlank()) {
            System.out.println("No se encontro una API valida.");
            return;
        }

        String url = "https://v6.exchangerate-api.com/v6/" + API_KEY + "/latest/USD";

        Optional<String> dataOpt = PrincipalConBusqueda.fetchData(url);

        if (dataOpt.isEmpty()) {
            System.out.println("Error al obtener informacion de la API");
            return;
        }

        Modelos apiData = new Gson().fromJson(dataOpt.get(), Modelos.class);

// si activamos esto muestra la lista completa de monedas!
       /* List<String> monedas = new ArrayList<>(apiData.conversion_rates().keySet());
       monedas.sort(String::compareTo);
       mostrarTodasLasMonedas(monedas);  */


        while (true) {
            System.out.println("****************************");
            System.out.println("Conversor de Monedas");
            System.out.println("\n+++++++++ Menu +++++++++++");
            System.out.println("1.     USD ==> ARS (Dolares a Peso Argentino)");
            System.out.println("2.     ARS ==> USD (Peso Argentino a Dolar)");
            System.out.println("3.     USD ==> GTQ (Dolares a Quetzales)");
            System.out.println("4.     GTQ ==> USD (Quetzales a Dolares)");
            System.out.println("5.     USD ==> KRW (Dolares a Wones)");
            System.out.println("6.     KRW ==> USD (Wones a Dolares)");
            System.out.println("7.     USD ==> JPY (Dolares a Yenes)");
            System.out.println("8.     JPY ==> USD (Yenes a Dolares)");
            System.out.println("9.     USD ==> CNY (Dolares a Yuanes)");
            System.out.println("10.    CNY ==> USD (Yuanes a Dolares)");
            System.out.println("11.    USD ==> TWD (Dolar Americano  a Dolar Taiwanes)");
            System.out.println("12.    TWD ==> USD (Dolar Taiwanes a Dolar Americanos)");
            System.out.println("13.    USD ==> AUD (Dolar Americano a Dolar Australiano)");
            System.out.println("14.    AUD ==> USD (Dolar Australinao a Dolar Americano)");
            System.out.println("15.    Salir. ");
            System.out.println("Elige una opcion de la lista (1 a la 15)");

            String opcion = scanner.nextLine().trim();

            switch (opcion) {
                case "1" -> procesarConversion(apiData, "USD", "ARS");
                case "2" -> procesarConversion(apiData, "ARS", "USD");
                case "3" -> procesarConversion(apiData, "USD", "GTQ");
                case "4" -> procesarConversion(apiData, "GTQ", "USD");
                case "5" -> procesarConversion(apiData, "USD", "KRW");
                case "6" -> procesarConversion(apiData, "KRW", "USD");
                case "7" -> procesarConversion(apiData, "USD", "JPY");
                case "8" -> procesarConversion(apiData, "JPY", "USD");
                case "9" -> procesarConversion(apiData, "USD", "CNY");
                case "10" -> procesarConversion(apiData, "CNY", "USD");
                case "11" -> procesarConversion(apiData, "USD", "TWD");
                case "12" -> procesarConversion(apiData, "TWD", "USD");
                case "13" -> procesarConversion(apiData, "USD", "AUD");
                case "14" -> procesarConversion(apiData, "AUD", "USD");
                case "15" -> {
                    System.out.println("Programa finalizado.!");
                    return;
                }
                default -> System.out.println("Opcion no valida.  Intente de nuevo!  ");

            }
        }
    }

    private static void procesarConversion(Modelos apiData, String origen, String destino) {
        var tasaOpt = ConversorDeMonedas.calcularTasa(apiData, origen, destino);

        if (tasaOpt.isPresent()) {
            double tasa = tasaOpt.get();
            System.out.printf("Tasa de conversion: 1 %s = %.4f %s\n", origen, tasa, destino);

            System.out.println("Monto a convertir en " + origen + ": ");
            try {
                double monto = Double.parseDouble(scanner.nextLine());
                double convertido = monto * tasa;
                System.out.printf("%.2f %s equivale a %.2f %s\n", monto, origen, convertido, destino);


                // Guardar consulta en archivo JSON
                Map<String, Object> registro = new LinkedHashMap<>();
                registro.put("origen", origen);
                registro.put("destino", destino);
                registro.put("tasa_conversion", tasa);
                registro.put("monto_ingresado", monto);
                registro.put("monto_convertido", convertido);
                registro.put("fecha_hora", LocalDateTime.now().toString());

                List<Map<String, Object>> historial = new ArrayList<>();
                File archivo = new File(NOMBRE_ARCHIVO_HISTORIAL);

                if (archivo.exists()){
                    try(FileReader reader = new FileReader(archivo)){
                        JsonElement jsonElement = JsonParser.parseReader(reader);

                        if(jsonElement.isJsonArray()){
                            Type listType = new TypeToken<List<Map<String, Object>>>() {}.getType();
                            historial = new Gson().fromJson(jsonElement, listType);
                        }
                    }catch (IOException e) {
                        System.out.println("No se pudo leer el historial existente: " + e.getMessage());
                    }
                }

                historial.add(registro);

                try (FileWriter writer = new FileWriter(NOMBRE_ARCHIVO_HISTORIAL)) {
                    Gson gsonPretty = new GsonBuilder().setPrettyPrinting().create();
                    gsonPretty.toJson(historial, writer);
                    System.out.println("Consulta agregada al historial: " + NOMBRE_ARCHIVO_HISTORIAL);
                } catch (IOException e) {
                    System.out.println("Error al guardar el archivo: " + e.getMessage());
                }
            } catch (NumberFormatException e) {
                System.out.println("Monto invalido");
            }
        } else {
            System.out.println("No se pudo calcular la tasa de conversion entre " + origen + " y " + destino);
        }


    }

}