package com.main.sb_refe.controller;

import com.main.sb_refe.entites.TransactionDTO;
import com.main.sb_refe.service.TransactionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    @Autowired
    private TransactionService transactionService;

    @PostMapping("/create")
    public ResponseEntity<TransactionDTO> createTransaction(@RequestBody TransactionDTO transactionDTO){
        TransactionDTO saved=transactionService.createTransaction(transactionDTO);
        return  new ResponseEntity<>(saved,HttpStatus.CREATED);
    }

        @GetMapping("/user/{userId}")
        public ResponseEntity<List<TransactionDTO>> getUserTransaction(@PathVariable Long userId){
            List<TransactionDTO> get=transactionService.getUserTransaction(userId);
            return new ResponseEntity<>(get,HttpStatus.OK);
        }

}
