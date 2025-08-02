package com.main.sb_refe.exception;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ResourceNotFoundException extends RuntimeException {
  public ResourceNotFoundException (String message){
    super(message);
  }
}
