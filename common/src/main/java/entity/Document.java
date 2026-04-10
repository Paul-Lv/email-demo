package entity;

import jakarta.persistence.*;
//import org.springframework.data.annotation.Id;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "documents")
public class Document {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    private String number;
    private String recipientEmail;
    private String status;  // DRAFT, SIGNED, SENT

    @Column(columnDefinition = "TEXT")
    private String metadataJson;

    @ElementCollection
    @CollectionTable(name = "document_attachments")
    @Column(name = "attachment_object_id")
    private List<String> attachmentObjectIds;  // ссылки на файлы в MinIO

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getNumber() {
        return number;
    }

    public void setNumber(String number) {
        this.number = number;
    }

    public String getRecipientEmail() {
        return recipientEmail;
    }

    public void setRecipientEmail(String recipientEmail) {
        this.recipientEmail = recipientEmail;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getMetadataJson() {
        return metadataJson;
    }

    public void setMetadataJson(String metadataJson) {
        this.metadataJson = metadataJson;
    }

    public List<String> getAttachmentObjectIds() {
        return attachmentObjectIds;
    }

    public void setAttachmentObjectIds(List<String> attachmentObjectIds) {
        this.attachmentObjectIds = attachmentObjectIds;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
// getters/setters
}
