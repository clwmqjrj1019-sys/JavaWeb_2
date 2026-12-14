package com.example.demo.model.service;

import com.example.demo.model.domain.Member;
import com.example.demo.model.dto.MemberForm;
import com.example.demo.model.repository.CommentRepository;
import com.example.demo.model.repository.MemberRepository;
import com.example.demo.model.repository.PostRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class MemberService implements UserDetailsService {  
    @Autowired
    private MemberRepository memberRepository;
    @Autowired  
    private PasswordEncoder passwordEncoder;
    public Member signup(MemberForm form) {  
        if (isBlank(form.getUsername()) || isBlank(form.getPassword()) || isBlank(form.getName())) {
            throw new IllegalArgumentException("아이디, 비밀번호, 이름은 필수입니다.");
        }
        if (memberRepository.existsByUsername(form.getUsername())) {
            throw new IllegalArgumentException("이미 사용 중인 아이디입니다.");
        }
        Member member = new Member();
        member.setUsername(form.getUsername());
        member.setPassword(passwordEncoder.encode(form.getPassword()));  
        member.setName(form.getName());
        member.setRole("USER");  
        return memberRepository.save(member);  
    }
    @Override  
    public UserDetails loadUserByUsername(String username)
        throws UsernameNotFoundException {
        Member member = memberRepository.findByUsername(username)
            .orElseThrow(() -> new UsernameNotFoundException("회원 없음 : " + username));
        return User.builder()  
            .username(member.getUsername())
            .password(member.getPassword())  
            .roles(member.getRole())  
            .build();
    }
     
    public Member findByUsername(String username) {
        return memberRepository.findByUsername(username)
            .orElseThrow(() -> new IllegalArgumentException(
        "회원이 존재하지 않습니다 : " + username));
    }
    public List<Member> findAll() {  
        return memberRepository.findAll(Sort.by("id"));
    }
     
    private static final List<String> ROLES = List.of("USER", "ADMIN");
    @PreAuthorize("hasRole('ADMIN')")  
    public Member changeRole(Long id, String newRole) {  
        if (!ROLES.contains(newRole)) {  
            throw new IllegalArgumentException("허용되지 않는 권한입니다 : " + newRole);
        }
        Member member = memberRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("회원이 존재하지 않습니다."));
        member.setRole(newRole);
        return memberRepository.save(member);  
    }
    @Autowired  
    private PostRepository postRepository;
    @Autowired
    private CommentRepository commentRepository;
    @PreAuthorize("hasRole('ADMIN')")  
    public void deleteMember(Long id) {  
        Member member = memberRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("회원이 존재하지 않습니다."));
        checkNotMe(member);  
        if (postRepository.existsByAuthor(member) || commentRepository.existsByAuthor(member)) {
            throw new IllegalArgumentException("작성한 글이나 댓글이 있는 회원은 삭제할 수 없습니다.");
        }
        memberRepository.delete(member);  
    }
    private void checkNotMe(Member member) {
        if (member.getUsername().equals(SecurityContextHolder.getContext().getAuthentication().getName())) {
            throw new IllegalArgumentException("자기 자신의 권한 변경·삭제는 할 수 없습니다.");
        }
    }
    public Optional<Member> findById(Long id) {
        return memberRepository.findById(id);
    }
    private boolean isBlank(String value) { return value == null || value.isBlank(); }  
}
