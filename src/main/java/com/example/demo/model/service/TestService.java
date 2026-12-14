package com.example.demo.model.service;

import com.example.demo.model.domain.TestDB;
import com.example.demo.model.repository.TestRepository;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service  
public class TestService {
    @Autowired  
    private TestRepository testRepository;
    public List<TestDB> findAll() {
        return testRepository.findAll();
    }
}
