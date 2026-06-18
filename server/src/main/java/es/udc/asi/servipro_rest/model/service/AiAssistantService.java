package es.udc.asi.servipro_rest.model.service;

import es.udc.asi.servipro_rest.model.domain.Categoria;
import es.udc.asi.servipro_rest.model.domain.PerfilProfesional;
import es.udc.asi.servipro_rest.model.repository.CategoriaDao;
import es.udc.asi.servipro_rest.model.repository.PerfilProfesionalDao;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class AiAssistantService {

    @Autowired private CategoriaDao categoriaDao;
    @Autowired private PerfilProfesionalDao perfilDao;

    @Value("${app.gemini.api-key}")
    private String geminiApiKey;

    @Value("${app.gemini.api-url}")
    private String geminiApiUrl;

    /**
     * Receives a user's natural language query, sends it to Gemini with the full catalog of professionals,
     * and returns matching professionals.
     */
    public Map<String, Object> searchWithAI(String userQuery) {
        List<PerfilProfesional> todosProfesionales = perfilDao.findByActivoTrue();

        String profesList = todosProfesionales.stream()
            .map(p -> String.format("{id: %d, categoria: '%s', tarifa: %.2f, ubicacion: '%s', descripcion: '%s'}", 
                p.getId(), p.getCategoria().getNombre(), p.getTarifaHora(), p.getUbicacion(), p.getDescripcion().replace("\n", " ").replace("\"", "'")))
            .collect(Collectors.joining(",\n"));

        String prompt = """
            Petición del usuario: "%s"
            
            Lista de Profesionales Activos:
            [%s]
            
            Instrucciones:
            1. Analiza cuidadosamente la petición en lenguaje natural. Puede ser sobre precio (ej: "el más barato"), categoría, ubicación, o una descripción general de un problema.
            2. Filtra la lista de profesionales y selecciona SOLAMENTE los IDs que mejor cumplan con la petición.
            3. Si la petición es genérica de una categoría, devuelve todos los de esa categoría. Si pide uno en concreto (ej. el más barato), devuelve solo ese ID.
            4. Si la petición NO tiene nada que ver con buscar servicios profesionales, devuelve la lista vacía [] y explica que solo puedes ayudar a buscar profesionales de la plataforma.
            
            Responde SOLO con este formato JSON estricto (sin usar bloques markdown como ```json):
            {"profesionalIds": [1, 5], "razonamiento": "<explicación breve y amigable para el usuario>"}
            """.formatted(userQuery.replace("\"", "'").replace("\n", " "), profesList);

        try {
            java.net.http.HttpClient client = java.net.http.HttpClient.newHttpClient();
            
            // Construir el JSON manualmente para asegurar compatibilidad exacta con la API de Gemini
            String jsonPayload = "{\"contents\":[{\"role\":\"user\",\"parts\":[{\"text\":\"" + 
                                  prompt.replace("\"", "\\\"").replace("\n", "\\n") + 
                                  "\"}]}]}";

            java.net.http.HttpRequest request = java.net.http.HttpRequest.newBuilder()
                .uri(java.net.URI.create(geminiApiUrl + "?key=" + geminiApiKey))
                .header("Content-Type", "application/json")
                .POST(java.net.http.HttpRequest.BodyPublishers.ofString(jsonPayload))
                .build();

            java.net.http.HttpResponse<String> httpResponse = client.send(request, java.net.http.HttpResponse.BodyHandlers.ofString());
            String response = httpResponse.body();
            
            if (httpResponse.statusCode() != 200) {
                throw new RuntimeException("Error from API: " + httpResponse.statusCode() + " " + response);
            }

            // Parse Gemini response to extract JSON
            List<Long> profesionalIds = extractProfesionalIdsFromGeminiResponse(response);
            String aiMessage = extractRazonamientoFromGeminiResponse(response);
            if (aiMessage == null) {
                aiMessage = "He analizado tu petición y encontrado los siguientes profesionales que encajan.";
            }

            if (profesionalIds.isEmpty() && !response.contains("\"profesionalIds\":")) {
                // If it really failed to parse completely, return all as fallback
                return Map.of("profesionalIds", List.of(), "profesionales", todosProfesionales, "aiMessage", aiMessage, "geminiRawResponse", response);
            }

            List<PerfilProfesional> profesionalesFiltrados = todosProfesionales.stream()
                .filter(p -> profesionalIds.contains(p.getId()))
                .collect(Collectors.toList());

            return Map.of(
                "profesionalIds", profesionalIds,
                "profesionales", profesionalesFiltrados,
                "aiMessage", aiMessage,
                "geminiRawResponse", response
            );

        } catch (Exception e) {
            e.printStackTrace();
            // Fallback: return all professionals when AI is not available
            return Map.of(
                "error", "Asistente IA no disponible: " + e.getMessage(),
                "aiMessage", "El servicio de IA está temporalmente sobrecargado. Mostrando todos los profesionales disponibles.",
                "profesionales", perfilDao.findByActivoTrue()
            );
        }
    }

    private List<Long> extractProfesionalIdsFromGeminiResponse(String rawResponse) {
        if (rawResponse == null) return List.of();
        try {
            var matcher = java.util.regex.Pattern.compile("\"profesionalIds\"\\s*:\\s*\\[([^\\]]*)\\]")
                .matcher(rawResponse);
            if (matcher.find()) {
                String idsString = matcher.group(1);
                if (idsString.trim().isEmpty()) return List.of();
                return java.util.Arrays.stream(idsString.split(","))
                    .map(String::trim)
                    .map(Long::parseLong)
                    .collect(Collectors.toList());
            }
        } catch (Exception ignored) {}
        return List.of();
    }

    private String extractRazonamientoFromGeminiResponse(String rawResponse) {
        if (rawResponse == null) return null;
        try {
            var matcher = java.util.regex.Pattern.compile("\"razonamiento\"\\s*:\\s*\"([^\"]+)\"")
                .matcher(rawResponse);
            if (matcher.find()) {
                return matcher.group(1);
            }
        } catch (Exception ignored) {}
        return null;
    }
}
