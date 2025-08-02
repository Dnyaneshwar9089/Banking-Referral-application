package com.main.sb_refe.controller;

import com.main.sb_refe.entites.CreditTransaction;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class CreditTransactionController {


//    @GetMapping
//     public ResponseEntity<?> createTransaction(){
//         CreditTransaction creditTransaction=creteService.getTransactionDetails();
//         return new ResponseEntity<>(response, HttpStatus.OK);
//     }
}
