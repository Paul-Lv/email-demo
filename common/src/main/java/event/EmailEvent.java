package event;

import entity.Document;

import java.time.LocalDateTime;
import java.util.List;

public class EmailEvent {
    private String documentId;
    private String to;
    private String subject;
    private String body;
    private String eventType;  // DOCUMENT_CREATED, DOCUMENT_SIGNED, etc.
    private List<String> attachmentObjectIds;  // ссылки на файлы в MinIO
    private LocalDateTime createdAt;

    // Конструкторы
    public EmailEvent() {}

    public EmailEvent(String documentId, String to, String subject, String body,
                      String eventType, List<String> attachmentObjectIds) {
        this.documentId = documentId;
        this.to = to;
        this.subject = subject;
        this.body = body;
        this.eventType = eventType;
        this.attachmentObjectIds = attachmentObjectIds;
        this.createdAt = LocalDateTime.now();
    }

    // Статический фабричный метод из Document
    public static EmailEvent fromDocument(Document doc) {
        return new EmailEvent(
                doc.getId().toString(),
                doc.getRecipientEmail(),
                "Новый документ: " + doc.getNumber(),
                buildBody(doc),
                "DOCUMENT_CREATED",
                doc.getAttachmentObjectIds()
        );
    }

    private static String buildBody(Document doc) {
        return "<h1>Документ создан</h1>" +
                "<p>Номер: " + doc.getNumber() + "</p>" +
                "<p>Статус: " + doc.getStatus() + "</p>";
    }

    // Getters and Setters
    public String getDocumentId() { return documentId; }
    public void setDocumentId(String documentId) { this.documentId = documentId; }

    public String getTo() { return to; }
    public void setTo(String to) { this.to = to; }

    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }

    public String getBody() { return body; }
    public void setBody(String body) { this.body = body; }

    public String getEventType() { return eventType; }
    public void setEventType(String eventType) { this.eventType = eventType; }

    public List<String> getAttachmentObjectIds() { return attachmentObjectIds; }
    public void setAttachmentObjectIds(List<String> attachmentObjectIds) { this.attachmentObjectIds = attachmentObjectIds; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    @Override
    public String toString() {
        return "EmailEvent{" +
                "documentId='" + documentId + '\'' +
                ", to='" + to + '\'' +
                ", eventType='" + eventType + '\'' +
                ", attachmentCount=" + (attachmentObjectIds != null ? attachmentObjectIds.size() : 0) +
                '}';
    }
}