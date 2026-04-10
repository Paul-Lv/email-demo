package dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public class CreateDocumentRequest {

    @NotBlank(message = "Номер документа обязателен")
    private String number;

    @NotBlank(message = "Email получателя обязателен")
    @Email(message = "Некорректный email")
    private String recipientEmail;

    private String description;

    // Конструкторы
    public CreateDocumentRequest() {
    }

    public CreateDocumentRequest(String number, String recipientEmail, String description) {
        this.number = number;
        this.recipientEmail = recipientEmail;
        this.description = description;
    }

    // Getters and Setters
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

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    @Override
    public String toString() {
        return "CreateDocumentRequest{" +
                "number='" + number + '\'' +
                ", recipientEmail='" + recipientEmail + '\'' +
                ", description='" + description + '\'' +
                '}';
    }
}
