package com.RMSTask.controllers;

import com.RMSTask.dtos.JobRequest;
import com.RMSTask.dtos.LoginRequest;
import com.RMSTask.dtos.SignupRequest;
import com.RMSTask.models.Job;
import com.RMSTask.models.Profile;
import com.RMSTask.models.User;
import com.RMSTask.repositories.ProfileRepository;
import com.RMSTask.services.JobService;
import com.RMSTask.config.JwtService;
import com.RMSTask.services.ProfileService;
import com.RMSTask.services.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.*;

@RestController
public class UserController {

    @Autowired private UserService userService;
    @Autowired private JwtService jwtService;
    @Autowired private ProfileService profileService;
    @Autowired private JobService jobService;
    @Autowired private ProfileRepository profileRepository;

    private String getToken(String authHeader) {
        if (authHeader == null) return null;
        if (authHeader.startsWith("Bearer ")) return authHeader.substring(7);
        return authHeader;
    }

    private ResponseEntity<Map<String, String>> unauthorized(String msg) {
        Map<String, String> m = new HashMap<>();
        m.put("error", msg);
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(m);
    }

    private ResponseEntity<Map<String, String>> forbidden(String msg) {
        Map<String, String> m = new HashMap<>();
        m.put("error", msg);
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(m);
    }

    @PostMapping("/signup")
    public ResponseEntity<?> signup(@RequestBody SignupRequest req) {
        if (req.getEmail() == null || req.getPassword() == null || req.getUserType() == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "Email/Password/UserType required"));
        }
        if (!Objects.equals(req.getUserType(), "Applicant") && !Objects.equals(req.getUserType(), "Admin")) {
            return ResponseEntity.badRequest().body(Map.of("error", "UserType must be Admin or Applicant"));
        }
        if (userService.findByEmail(req.getEmail()).isPresent()) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error", "Email already registered"));
        }
        User u = new User();
        u.setName(req.getName());
        u.setEmail(req.getEmail());
        u.setAddress(req.getAddress());
        u.setUserType(req.getUserType());
        u.setPasswordHash(req.getPassword());
        u.setProfileHeadline(req.getProfileHeadline());
        User saved = userService.signup(u);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest req) {
        return userService.validateLogin(req.getEmail(), req.getPassword())
                .<ResponseEntity<?>>map(u -> {
                    String token = jwtService.generateToken(u.getUserId(), u.getEmail(), u.getUserType());
                    return ResponseEntity.ok(Map.of("token", token));
                })
                .orElse(ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Invalid credentials")));
    }

    @PostMapping("/uploadResume")
    public ResponseEntity<?> uploadResume(@RequestHeader(name = "Authorization", required = false) String auth,
                                          @RequestParam("file") MultipartFile file) throws IOException {
        String token = getToken(auth);
        if (token == null || !jwtService.isValid(token)) return unauthorized("Invalid or missing token");
        if (!"Applicant".equals(jwtService.getUserType(token))) return forbidden("Only Applicant can upload");
        Long uid = jwtService.getUserId(token);
        Optional<User> ou = userService.findById(uid);
        if (ou.isEmpty()) return unauthorized("User not found");
        Profile p = profileService.uploadAndProcess(ou.get(), file);
        return ResponseEntity.ok(p);
    }

    @PostMapping("/admin/job")
    public ResponseEntity<?> createJob(@RequestHeader(name = "Authorization", required = false) String auth,
                                       @RequestBody JobRequest req) {
        String token = getToken(auth);
        if (token == null || !jwtService.isValid(token)) return unauthorized("Invalid or missing token");
        if (!"Admin".equals(jwtService.getUserType(token))) return forbidden("Only Admin can create job");
        Long uid = jwtService.getUserId(token);
        Optional<User> admin = userService.findById(uid);
        if (admin.isEmpty()) return unauthorized("User not found");
        Job j = jobService.createJob(req.getTitle(), req.getDescription(), req.getCompanyName(), admin.get());
        return ResponseEntity.status(HttpStatus.CREATED).body(j);
    }

    @GetMapping("/admin/job/{jobId}")
    public ResponseEntity<?> getJob(@RequestHeader(name = "Authorization", required = false) String auth,
                                    @PathVariable("jobId") Long jobId) {
        String token = getToken(auth);
        if (token == null || !jwtService.isValid(token)) return unauthorized("Invalid or missing token");
        if (!"Admin".equals(jwtService.getUserType(token))) return forbidden("Only Admin can view job details");
        return jobService.getJob(jobId)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "Job not found")));
    }

    @GetMapping("/admin/applicants")
    public ResponseEntity<?> getApplicants(@RequestHeader(name = "Authorization", required = false) String auth) {
        String token = getToken(auth);
        if (token == null || !jwtService.isValid(token)) return unauthorized("Invalid or missing token");
        if (!"Admin".equals(jwtService.getUserType(token))) return forbidden("Only Admin can view applicants");
        return ResponseEntity.ok(userService.findAll());
    }

    @GetMapping("/admin/applicant/{applicantId}")
    public ResponseEntity<?> getApplicantProfile(@RequestHeader(name = "Authorization", required = false) String auth,
                                                 @PathVariable("applicantId") Long applicantId) {
        String token = getToken(auth);
        if (token == null || !jwtService.isValid(token)) return unauthorized("Invalid or missing token");
        if (!"Admin".equals(jwtService.getUserType(token))) return forbidden("Only Admin can view applicant details");
        return profileRepository.findByApplicant_UserId(applicantId)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "Profile not found")));
    }

    @GetMapping("/jobs")
    public ResponseEntity<?> listJobs(@RequestHeader(name = "Authorization", required = false) String auth) {
        String token = getToken(auth);
        if (token == null || !jwtService.isValid(token)) return unauthorized("Invalid or missing token");
        return ResponseEntity.ok(jobService.listJobs());
    }

    @GetMapping("/jobs/apply")
    public ResponseEntity<?> apply(@RequestHeader(name = "Authorization", required = false) String auth,
                                   @RequestParam("job_id") Long jobId) {
        String token = getToken(auth);
        if (token == null || !jwtService.isValid(token)) return unauthorized("Invalid or missing token");
        if (!"Applicant".equals(jwtService.getUserType(token))) return forbidden("Only Applicant can apply");
        Long uid = jwtService.getUserId(token);
        Optional<User> ou = userService.findById(uid);
        if (ou.isEmpty()) return unauthorized("User not found");
        Optional<Job> jobOpt = jobService.getJob(jobId);
        if (jobOpt.isEmpty()) return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "Job not found"));
        Job job = jobOpt.get();
        Job saved = jobService.applyToJob(job, ou.get()).orElse(job);
        return ResponseEntity.ok(saved);
    }
}
