package service;

import dto.CreateDocumentRequest;
import entity.Document;
import event.EmailEvent;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import repository.DocumentRepository;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@Slf4j
public class DocumentService {

    @Autowired
    private DocumentRepository documentRepository;

    @Autowired
    private KafkaTemplate<String, EmailEvent> kafkaTemplate;

    @Autowired
    private MinioClient minioClient;

    @Transactional  // ← атомарность: БД + Kafka
    public Document createDocument(CreateDocumentRequest request, List<MultipartFile> files) throws Exception {

        // 1. Сохраняем документ в БД
        Document doc = new Document();
        doc.setNumber(request.getNumber());
        doc.setRecipientEmail(request.getRecipientEmail());
        doc.setStatus("DRAFT");
        doc.setCreatedAt(LocalDateTime.now());

        // 2. Загружаем файлы в MinIO и сохраняем их ID
        List<String> attachmentIds = new ArrayList<>();
        for (MultipartFile file : files) {
            String objectId = UUID.randomUUID().toString();
            minioClient.putObject(PutObjectArgs.builder()
                    .bucket("attachments")
                    .object(objectId)
                    .stream(file.getInputStream(), file.getSize(), -1)
                    .contentType(file.getContentType())
                    .build());
            attachmentIds.add(objectId);
        }
        doc.setAttachmentObjectIds(attachmentIds);

        Document savedDoc = documentRepository.save(doc);

        // 3. Отправляем событие в Kafka (в той же транзакции)
        EmailEvent event = EmailEvent.fromDocument(savedDoc);

        kafkaTemplate.executeInTransaction(t -> {
            t.send("email-notifications", event);
            return true;
        });

        log.info("Document created and event sent: {}", savedDoc.getId());
        return savedDoc;
    }


}
