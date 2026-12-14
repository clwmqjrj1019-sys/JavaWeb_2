package com.example.demo.model.dto;

import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

@Data
public class PostForm {  
    private String title;  
    private String content;  
     
    private Integer capacity;
     
    private MultipartFile poster;
}
