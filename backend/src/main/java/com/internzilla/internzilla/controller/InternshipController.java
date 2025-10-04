package com.internzilla.internzilla.controller;

import com.internzilla.internzilla.model.Internship;
import com.internzilla.internzilla.model.User;
import com.internzilla.internzilla.repository.InternshipRepository;
import com.internzilla.internzilla.repository.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/internships")
public class InternshipController {

    private final InternshipRepository internshipRepository;
    private final UserRepository userRepository;

    public InternshipController(InternshipRepository internshipRepository, UserRepository userRepository) {
        this.internshipRepository = internshipRepository;
        this.userRepository = userRepository;
    }

    @GetMapping("/all")
    public ResponseEntity<List<Internship>> getAllInternships() {
        return ResponseEntity.ok(internshipRepository.findAll());
    }
    
    @PostMapping("/post")
    public ResponseEntity<?> postInternship(@RequestBody Internship internship, @AuthenticationPrincipal UserDetails userDetails) {
        User recruiter = userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("Error: Recruiter not found."));

        internship.setRecruiterId(recruiter.getId());
        Internship savedInternship = internshipRepository.save(internship);
        
        return ResponseEntity.ok(savedInternship);
    }

    // This new endpoint gets the logged-in recruiter's own postings
    @GetMapping("/my-postings")
    public ResponseEntity<List<Internship>> getMyPostings(@AuthenticationPrincipal UserDetails userDetails) {
        User recruiter = userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("Error: Recruiter not found."));
        
        List<Internship> myInternships = internshipRepository.findByRecruiterId(recruiter.getId());
        return ResponseEntity.ok(myInternships);
    }
}

