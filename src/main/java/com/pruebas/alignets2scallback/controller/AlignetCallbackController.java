package com.pruebas.alignets2scallback.controller;

import com.pruebas.alignets2scallback.model.TransactionNotification;
import com.pruebas.alignets2scallback.repository.TransactionNotificationRepository;
import com.pruebas.alignets2scallback.service.SignatureVerificationService;
import org.json.JSONObject;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/alignet")
public class AlignetCallbackController {

    private final SignatureVerificationService signatureService;
    private final TransactionNotificationRepository notificationRepository;

    public AlignetCallbackController(SignatureVerificationService signatureService,
                                     TransactionNotificationRepository notificationRepository) {
        this.signatureService = signatureService;
        this.notificationRepository = notificationRepository;
    }

    @PostMapping("/callback")
    public ResponseEntity<String> recibirNotificacion(
            @RequestBody String body,
            @RequestHeader("signature") String signature) {

        System.out.println("Notificación recibida de Alignet:");
        System.out.println("Header signature: " + signature);
        System.out.println("Body JSON: " + body);

        try {
            boolean firmaValida = signatureService.verify(body, signature);

            if (!firmaValida) {
                System.err.println("Firma inválida. Rechazando notificación.");
                return ResponseEntity.badRequest().body("Invalid signature");
            }

            System.out.println("Firma válida. Procesando notificación...");

            JSONObject json = new JSONObject(body);

            String merchantCode = json.optString("merchant_code");
            String merchantOperationNumber = json.optString("merchant_operation_number");
            JSONObject transaction = json.optJSONObject("transaction");
            JSONObject meta = json.optJSONObject("meta");

            String transactionId = transaction.optString("transaction_id");
            String state = transaction.optString("state");
            String amount = transaction.optString("amount");
            String currency = transaction.optString("currency");

            JSONObject status = meta.optJSONObject("status");
            String code = status.optString("code");
            String message = status.optJSONArray("message_ilgn")
                    .optJSONObject(0)
                    .optString("value");

            if (notificationRepository.findByMerchantOperationNumber(merchantOperationNumber) != null) {
                System.out.println("Notificación ya registrada: " + merchantOperationNumber);
                return ResponseEntity.ok("Already processed");
            }

            TransactionNotification notification = new TransactionNotification();
            notification.setMerchantCode(merchantCode);
            notification.setMerchantOperationNumber(merchantOperationNumber);
            notification.setTransactionId(transactionId);
            notification.setState(state);
            notification.setAmount(amount);
            notification.setCurrency(currency);
            notification.setCode(code);
            notification.setMessage(message);

            notificationRepository.save(notification);

            System.out.println("Notificación guardada exitosamente en BD.");

            return ResponseEntity.ok("OK");

        } catch (Exception e) {
            System.err.println("Error procesando notificación: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.internalServerError().body("Internal error");
        }
    }
}