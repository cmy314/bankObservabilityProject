package com.bank.transaction.domain;

import jakarta.persistence.*;

import java.math.BigDecimal;

@Entity
@Table(name = "accounts")
public class AccountEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "user_id", nullable = false, length = 10)
    private String bizUserId;
    @Column(name = "id_number", nullable = false)
    private String idNumber;
    @Column(name = "card_no", nullable = false, unique = true, length = 19)
    private String cardNo;
    @Column(name = "card_pin", nullable = false, length = 32)
    private String cardPin;
    private BigDecimal balance;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getBizUserId() { return bizUserId; }
    public void setBizUserId(String bizUserId) { this.bizUserId = bizUserId; }
    public String getIdNumber() { return idNumber; }
    public void setIdNumber(String idNumber) { this.idNumber = idNumber; }
    public String getCardNo() { return cardNo; }
    public void setCardNo(String cardNo) { this.cardNo = cardNo; }
    public String getCardPin() { return cardPin; }
    public void setCardPin(String cardPin) { this.cardPin = cardPin; }
    public BigDecimal getBalance() { return balance; }
    public void setBalance(BigDecimal balance) { this.balance = balance; }
}
