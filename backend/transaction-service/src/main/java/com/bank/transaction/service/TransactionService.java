package com.bank.transaction.service;

import com.bank.transaction.entity.TransferRecord;
import com.bank.transaction.entity.PaymentRecord;
import com.bank.transaction.repository.TransferRepository;
import com.bank.transaction.repository.PaymentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Service
public class TransactionService {
    private final TransferRepository transferRepository;
    private final PaymentRepository paymentRepository;

    public TransactionService(TransferRepository transferRepository, PaymentRepository paymentRepository) {
        this.transferRepository = transferRepository;
        this.paymentRepository = paymentRepository;
    }

    @Transactional
    public Map<String, Object> transfer(Long fromUserId, Long toUserId, BigDecimal amount, String remark) {
        TransferRecord record = new TransferRecord();
        record.setFromUserId(fromUserId);
        record.setToUserId(toUserId);
        record.setAmount(amount);
        record.setRemark(remark);
        record.setStatus("SUCCESS");
        transferRepository.save(record);
        
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("transactionId", record.getTransactionId());
        result.put("message", "转账成功");
        return result;
    }

    @Transactional
    public Map<String, Object> pay(Long userId, Long merchantId, BigDecimal amount) {
        PaymentRecord record = new PaymentRecord();
        record.setUserId(userId);
        record.setMerchantId(merchantId);
        record.setAmount(amount);
        record.setStatus("SUCCESS");
        paymentRepository.save(record);
        
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("orderNo", record.getOrderNo());
        result.put("message", "支付成功");
        return result;
    }

    @Transactional
    public Map<String, Object> refund(String orderNo, BigDecimal amount) {
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("refundNo", "REF" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        result.put("message", "退款成功");
        return result;
    }
}
