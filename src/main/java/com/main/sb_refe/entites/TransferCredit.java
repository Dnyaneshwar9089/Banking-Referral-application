package com.main.sb_refe.entites;

import lombok.Data;

@Data
public class TransferCredit {
    Long senderId;
    Long receiverId;
    double amount;
}
