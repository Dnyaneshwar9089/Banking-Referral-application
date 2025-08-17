package com.main.sb_refe.entites;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TransactionDTO {

    private String senderName;
    private String receiverName;

    private Long senderId;
    private Long receiverId;
    private double amount;
    private String type;
    private String description;
}
