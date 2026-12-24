package com.clipify.controller;

import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.File;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/mail")
public class EmailController {

    private final JavaMailSender javaMailSender;

    @PostMapping("/send")
    public ResponseEntity<String> sendMail() {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom("mayankmisal21@gmail.com");
            message.setTo("pranavmisal007@gmail.com");
            message.setSubject("Simple test from the spring boot app");
            message.setText("This is the test message from the Clipify spring boot application!");

            javaMailSender.send(message);
            return new ResponseEntity<>("Success", HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>("Failed " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping("/sendEmailAt")
    public ResponseEntity<String> sendMailWithAttachment() {
        long start = System.currentTimeMillis();
        try {
            MimeMessage message = javaMailSender.createMimeMessage();
            MimeMessageHelper mimeMessageHelper = new MimeMessageHelper(message, true);

            mimeMessageHelper.setFrom("mayankmisal21@gmail.com");
            mimeMessageHelper.setTo("pranavmisal007@gmail.com");
            mimeMessageHelper.setSubject("Simple test from the spring boot app");
            mimeMessageHelper.setText("This is the test message from the Clipify spring boot application!");

            mimeMessageHelper.addAttachment("attachment.pdf", new File("C:\\Users\\Pranav\\Desktop\\attachment.pdf"));
            mimeMessageHelper.addAttachment("att.png", new File("C:\\Users\\Pranav\\Desktop\\att.png"));
            javaMailSender.send(message);
            log.info("Time : {}", System.currentTimeMillis() - start);
            return new ResponseEntity<>("Success", HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>("Failed " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}
