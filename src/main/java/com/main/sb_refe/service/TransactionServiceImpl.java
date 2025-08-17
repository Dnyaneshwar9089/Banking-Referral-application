package com.main.sb_refe.service;

import com.main.sb_refe.entites.Transaction;
import com.main.sb_refe.entites.TransactionDTO;
import com.main.sb_refe.entites.User;
import com.main.sb_refe.repository.TransactionRepository;
import com.main.sb_refe.repository.UserRepository;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class TransactionServiceImpl implements TransactionService{

    @Autowired
    private TransactionRepository transactionRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ModelMapper modelMapper;


    @Override
    public TransactionDTO createTransaction(TransactionDTO dto) {
        User senderUser = userRepository.findById(dto.getSenderId())
                .orElseThrow(() -> new UsernameNotFoundException("Sender not found"));
        User receiverUser = userRepository.findById(dto.getReceiverId())
                .orElseThrow(() -> new UsernameNotFoundException("Receiver not found"));

        if (dto.getAmount() <= 0)
            throw new IllegalArgumentException("Enter a valid amount");

        if (dto.getAmount() > senderUser.getCredit())
            throw new IllegalArgumentException("Insufficient balance");

        // Update credits
        senderUser.setCredit(senderUser.getCredit() - dto.getAmount());
        receiverUser.setCredit(receiverUser.getCredit() + dto.getAmount());
        userRepository.save(senderUser);
        userRepository.save(receiverUser);

        // Save transaction
        Transaction transaction = new Transaction();
        transaction.setSenderId(dto.getSenderId());
        transaction.setReceiverId(dto.getReceiverId());
        transaction.setAmount(dto.getAmount());
        transaction.setType(dto.getType());
        transaction.setDescription(dto.getDescription());
        transaction.setLocalDateTime(LocalDateTime.now());
        Transaction savedTransaction = transactionRepository.save(transaction);

        // Return DTO
        return modelMapper.map(savedTransaction,TransactionDTO.class);
    }

    @Override
    public List<TransactionDTO> getUserTransaction(Long userId) {
        List<Transaction> transactions = transactionRepository.findBySenderIdOrReceiverId(userId,userId);



        return transactions.stream().map(transaction -> {
            TransactionDTO dto = new TransactionDTO();
            User sender=userRepository.findById(transaction.getSenderId()).orElseThrow(()->new UsernameNotFoundException("user not found"));
            dto.setSenderName(sender.getUserName());
            User receiver=userRepository.findById(transaction.getReceiverId()).orElseThrow(()->new UsernameNotFoundException("user not found"));
            dto.setReceiverName(receiver.getUserName());
            dto.setSenderId(transaction.getSenderId());
            dto.setReceiverId(transaction.getReceiverId());
            dto.setType(transaction.getType());
            dto.setAmount(transaction.getAmount());
            dto.setType(transaction.getType());
            dto.setDescription(transaction.getDescription());
            return dto;

        }).collect(Collectors.toList());
    }

}
