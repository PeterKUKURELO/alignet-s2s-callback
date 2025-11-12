package com.pruebas.alignets2scallback.model;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * Representa la notificación recibida del flujo Server-to-Server de Alignet.
 */
@Entity
@Data
@Table(name = "transaction_notifications")
public class TransactionNotification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // --- Datos generales ---
    @Column(nullable = false)
    private String merchantCode;

    @Column(nullable = false)
    private String merchantOperationNumber;

    // --- Datos de la transacción ---
    private String transactionId;
    private String state;
    private String currency;
    private String amount;

    // --- Datos del resultado ---
    private String code;
    private String message;

    // --- Información de auditoría ---
    private LocalDateTime receivedAt = LocalDateTime.now();
}
