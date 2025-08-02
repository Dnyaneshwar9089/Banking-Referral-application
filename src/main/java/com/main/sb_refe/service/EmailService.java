package com.main.sb_refe.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class EmailService {
    @Autowired
    private JavaMailSender mailSender;

    public void sendSimpleEMail(String toEmail,String subject,String body){
        SimpleMailMessage simpleMailMessage=new SimpleMailMessage();
        simpleMailMessage.setFrom("rasaldnyaneshwar2020@gmail.com");
        simpleMailMessage.setTo("rasal9089@gmail.com");
        simpleMailMessage.setSubject(subject);
        simpleMailMessage.setText(body);
        log.info("email object {} :",simpleMailMessage);
          mailSender.send(simpleMailMessage);
    }
}
