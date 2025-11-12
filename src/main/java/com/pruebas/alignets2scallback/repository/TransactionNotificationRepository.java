package com.pruebas.alignets2scallback.repository;

import com.pruebas.alignets2scallback.model.TransactionNotification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TransactionNotificationRepository extends JpaRepository<TransactionNotification, Long> {
    TransactionNotification findByMerchantOperationNumber(String merchantOperationNumber);
}
