package controller;



import dto.CreateDocumentRequest;
import entity.Document;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import service.DocumentService;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/documents")
public class DocumentController {

    private final DocumentService documentService;

    public DocumentController(DocumentService documentService) {
        this.documentService = documentService;
    }

    // Создание документа с вложениями
    @PostMapping
    public ResponseEntity<Document> createDocument(
            @RequestParam @Valid String number,
            @RequestParam @Valid String recipientEmail,
            @RequestParam(required = false) String description,
            @RequestParam(required = false) List<MultipartFile> attachments) throws Exception {

        CreateDocumentRequest request = new CreateDocumentRequest();
        request.setNumber(number);
        request.setRecipientEmail(recipientEmail);
        request.setDescription(description);

        Document doc = documentService.createDocument(request, attachments);
        return ResponseEntity.ok(doc);
    }

    // Получение документа по ID
    @GetMapping("/{id}")
    public ResponseEntity<Document> getDocument(@PathVariable UUID id) {
        return documentService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // Подписание документа (отправляет уведомление)
    @PostMapping("/{id}/sign")
    public ResponseEntity<Document> signDocument(@PathVariable UUID id) throws Exception {
        Document doc = documentService.signDocument(id);
        return ResponseEntity.ok(doc);
    }

    // Получение всех документов
    @GetMapping
    public ResponseEntity<List<Document>> getAllDocuments() {
        return ResponseEntity.ok(documentService.findAll());
    }
}
