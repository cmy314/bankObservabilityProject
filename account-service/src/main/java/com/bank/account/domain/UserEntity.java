package com.bank.account.domain;

import jakarta.persistence.*;

import java.time.LocalDate;

@Entity
@Table(name = "users")
public class UserEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "user_id", nullable = false, unique = true, length = 64)
    private String bizUserId;
    @Column(name = "full_name")
    private String fullName;
    @Column(name = "id_number", nullable = false)
    private String idNumber;
    @Column(name = "id_type")
    private String idType;
    @Column(nullable = false, unique = true, length = 32)
    private String phone;
    private String address;
    private String nationality;
    private String gender;
    @Column(name = "id_expiry")
    private LocalDate idExpiry;
    @Column(nullable = false)
    private String password;
    @Column(name = "bound_card_no", length = 19)
    private String boundCardNo;
    @Column(name = "card_pin")
    private String cardPin;
    private String occupation;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getBizUserId() { return bizUserId; }
    public void setBizUserId(String bizUserId) { this.bizUserId = bizUserId; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getIdNumber() { return idNumber; }
    public void setIdNumber(String idNumber) { this.idNumber = idNumber; }
    public String getIdType() { return idType; }
    public void setIdType(String idType) { this.idType = idType; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public String getNationality() { return nationality; }
    public void setNationality(String nationality) { this.nationality = nationality; }
    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }
    public LocalDate getIdExpiry() { return idExpiry; }
    public void setIdExpiry(LocalDate idExpiry) { this.idExpiry = idExpiry; }
    public String getBoundCardNo() { return boundCardNo; }
    public void setBoundCardNo(String boundCardNo) { this.boundCardNo = boundCardNo; }
    public String getCardPin() { return cardPin; }
    public void setCardPin(String cardPin) { this.cardPin = cardPin; }
    public String getOccupation() { return occupation; }
    public void setOccupation(String occupation) { this.occupation = occupation; }
}