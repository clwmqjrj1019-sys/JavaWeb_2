package com.example.demo.controller;

import com.example.demo.model.domain.Member;
import com.example.demo.model.dto.MemberForm;
import com.example.demo.model.dto.MemberResponse;
import com.example.demo.model.dto.RoleRequest;
import com.example.demo.model.service.MemberService;
import java.net.URI;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController  
@RequestMapping("/api/admin/members")  
public class AdminApiController {
    @Autowired
    MemberService memberService;
    @GetMapping  
    public List<MemberResponse> list() {
        List<Member> members = memberService.findAll();
        return members.stream().map(MemberResponse::from).toList();  
    }
    @GetMapping("/{id}")  
    public ResponseEntity<MemberResponse> get(@PathVariable Long id) {
        return memberService.findById(id)
            .map(member -> ResponseEntity.ok(MemberResponse.from(member)))  
            .orElse(ResponseEntity.notFound().build());  
    }
    @PostMapping  
    public ResponseEntity<?> create(@RequestBody MemberForm form) {
        try {
            Member saved = memberService.signup(form);  
            return ResponseEntity
                .created(URI.create("/api/admin/members/" + saved.getId()))  
                .body(MemberResponse.from(saved));
        } catch (IllegalArgumentException e) {  
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));  
        }
    }
    @PatchMapping("/{id}/role")  
    public ResponseEntity<?> changeRole(@PathVariable Long id, @RequestBody RoleRequest request) {
        try {
            Member member = memberService.changeRole(id, request.role());
            return ResponseEntity.ok(MemberResponse.from(member));  
        } catch (IllegalArgumentException e) {  
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
    @DeleteMapping("/{id}")  
    public ResponseEntity<?> delete(@PathVariable Long id) {
        try {
            memberService.deleteMember(id);
            return ResponseEntity.noContent().build();  
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}
