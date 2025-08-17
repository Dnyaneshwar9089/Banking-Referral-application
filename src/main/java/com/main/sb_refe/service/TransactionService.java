package com.main.sb_refe.service;

import com.main.sb_refe.entites.TransactionDTO;

import java.util.List;

public interface TransactionService {
    TransactionDTO createTransaction(TransactionDTO transactionDTO);

    List<TransactionDTO> getUserTransaction(Long userId);
}
