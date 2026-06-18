package es.udc.asi.servipro_rest.web;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.reactive.function.client.WebClient;

@RestController
@RequestMapping("/api/pdf")
public class PdfProxyResource {

    @Value("${app.pdf-service.url}")
    private String pdfServiceUrl;

    @GetMapping("/facturas/{filename}")
    public ResponseEntity<byte[]> proxyPdf(@PathVariable String filename) {
        try {
            WebClient client = WebClient.builder().baseUrl(pdfServiceUrl).build();
            byte[] pdfBytes = client.get()
                .uri("/facturas/" + filename)
                .retrieve()
                .bodyToMono(byte[].class)
                .block();

            return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + filename + "\"")
                .body(pdfBytes);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }
}
