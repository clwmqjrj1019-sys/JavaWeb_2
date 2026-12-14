package com.example.demo;

import com.example.demo.model.domain.TestDB;
import com.example.demo.model.service.TestService;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller  
public class DemoController {
    @GetMapping("/hello")  
    public String hello(Model model) {
        model.addAttribute("data", " 반갑습니다.");  
        return "hello";  
    }
    @GetMapping("/")
    public String index() {
        return "index";
    }
     
    @Autowired
    TestService testService;  
     
    @GetMapping("/testdb")
    public String getAllTestDBs(Model model) {
        List<TestDB> users = testService.findAll();
        model.addAttribute("users", users);
        return "testdb";
    }
}
