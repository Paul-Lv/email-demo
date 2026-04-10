package service;

import entity.EmailAudit;
import io.minio.GetObjectArgs;
import io.minio.MinioClient;
import jakarta.activation.DataSource;
import jakarta.mail.internet.MimeMessage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.DltHandler;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.annotation.RetryableTopic;
import org.springframework.kafka.retrytopic.TopicSuffixingStrategy;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.retry.annotation.Backoff;
import org.springframework.stereotype.Service;
import repository.EmailAuditRepository;
import event.EmailEvent;

import java.io.InputStream;
import java.time.LocalDateTime;

@Service
@Slf4j
public class EmailConsumerService {

    @Autowired
    private JavaMailSender mailSender;

    @Autowired
    private MinioClient minioClient;

    @Autowired
    private EmailAuditRepository auditRepository;

    @RetryableTopic(
            attempts = "4",
            backoff = @Backoff(delay = 2000, multiplier = 2.0),
            autoCreateTopics = "true",
            topicSuffixingStrategy = TopicSuffixingStrategy.SUFFIX_WITH_INDEX_VALUE
    )
    @KafkaListener(topics = "email-notifications", groupId = "email-group")
    public void consume(EmailEvent event) throws Exception {
        // Сохраняем начало обработки
        EmailAudit audit = new EmailAudit();
        audit.setDocumentId(event.getDocumentId());
        audit.setRecipientEmail(event.getTo());
        audit.setSubject(event.getSubject());
//        audit.setEventType(event.getType());
        audit.setCreatedAt(LocalDateTime.now());
        audit.setStatus("PROCESSING");
        audit = auditRepository.save(audit);

        try {
            sendEmail(event);

            // Обновляем статус на успех
            audit.setStatus("SENT");
            audit.setUpdatedAt(LocalDateTime.now());
            auditRepository.save(audit);

        } catch (Exception e) {
            // Обновляем статус на ошибку
            audit.setStatus("FAILED");
            audit.setErrorMessage(e.getMessage());
            audit.setUpdatedAt(LocalDateTime.now());
            auditRepository.save(audit);

            throw e;  // для retry-механизма
        }
    }

    @DltHandler
    public void handleDlt(EmailEvent event, @Header(KafkaHeaders.RECEIVED_TOPIC) String topic) {
        log.error("Message moved to DLT: {}", event);

        // Сохраняем в отдельную таблицу для ручного разбора
        EmailAudit audit = new EmailAudit();
        audit.setDocumentId(event.getDocumentId());
        audit.setRecipientEmail(event.getTo());
        audit.setStatus("DLQ");
        audit.setErrorMessage("Moved to Dead Letter Topic after 3 retries");
        audit.setCreatedAt(LocalDateTime.now());
        auditRepository.save(audit);
    }

    private void sendEmail(EmailEvent event) throws Exception {
        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true);

        helper.setTo(event.getTo());
        helper.setSubject(event.getSubject());
        helper.setText(event.getBody(), true);

        // Добавляем вложения из MinIO
        for (String objectId : event.getAttachmentObjectIds()) {
            InputStream is = minioClient.getObject(GetObjectArgs.builder()
                    .bucket("attachments")
                    .object(objectId)
                    .build());
            helper.addAttachment(objectId + ".bin", (DataSource) is);
        }

        mailSender.send(message);
    }
}