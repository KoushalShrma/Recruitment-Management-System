package com.RMSTask.services;

import com.RMSTask.models.Profile;
import com.RMSTask.models.User;
import com.RMSTask.repositories.ProfileRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.client.RestTemplate;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;

@Service
public class ProfileService {

    @Autowired
    private ProfileRepository profileRepository;

    @Value("${app.upload.dir}")
    private String uploadDir;

    @Value("${app.resume.api.key:}")
    private String apiKey;

    private final RestTemplate rest = new RestTemplate();

    private boolean isAllowedExt(String filename) {
        String f = filename == null ? "" : filename.toLowerCase();
        return f.endsWith(".pdf") || f.endsWith(".docx");
    }

    public Profile uploadAndProcess(User applicant, MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) throw new IllegalArgumentException("File is empty");
        if (!isAllowedExt(file.getOriginalFilename())) throw new IllegalArgumentException("Only PDF or DOCX files are allowed");

        Path folder = Paths.get(uploadDir);
        Files.createDirectories(folder);

        String safeName = System.currentTimeMillis() + "_" + Objects.requireNonNull(file.getOriginalFilename()).replaceAll("[^a-zA-Z0-9._-]", "_");
        Path fullPath = folder.resolve(safeName);
        Files.write(fullPath, file.getBytes());

        Profile profile = profileRepository.findByApplicant_UserId(applicant.getUserId()).orElseGet(Profile::new);
        profile.setApplicant(applicant);
        profile.setResumeFileAddress(fullPath.toString());

        if (apiKey != null && !apiKey.isBlank()) {
            try {
                Map<String, Object> parsed = callResumeApi(fullPath.toFile());
                profile.setName(asString(parsed.get("name")));
                profile.setEmail(asString(parsed.get("email")));
                profile.setPhone(asString(parsed.get("phone")));
                profile.setSkills(joinArray(parsed.get("skills")));
                profile.setEducation(joinNames(parsed.get("education")));
                profile.setExperience(joinExperience(parsed.get("experience")));
            } catch (Exception ignored) {
            }
        }

        return profileRepository.save(profile);
    }

    private Map<String, Object> callResumeApi(File resumeFile) throws IOException {
        String url = "https://api.apilayer.com/resume_parser/upload";
        byte[] bytes = Files.readAllBytes(resumeFile.toPath());

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
        headers.set("apikey", apiKey);

        HttpEntity<byte[]> entity = new HttpEntity<>(bytes, headers);
        ResponseEntity<Map> resp = rest.exchange(url, HttpMethod.POST, entity, Map.class);
        return resp.getBody() == null ? new HashMap<>() : resp.getBody();
    }

    private String asString(Object o) { return o == null ? null : String.valueOf(o); }

    private String joinArray(Object o) {
        if (o instanceof Collection<?> col) {
            List<String> parts = new ArrayList<>();
            for (Object x : col) parts.add(asString(x));
            return String.join(", ", parts);
        }
        return null;
    }

    private String joinNames(Object o) {
        if (o instanceof Collection<?> col) {
            List<String> parts = new ArrayList<>();
            for (Object x : col) {
                if (x instanceof Map<?,?> m) {
                    Object name = m.get("name");
                    if (name != null) parts.add(String.valueOf(name));
                }
            }
            return String.join(", ", parts);
        }
        return null;
    }

    private String joinExperience(Object o) {
        if (o instanceof Collection<?> col) {
            List<String> parts = new ArrayList<>();
            for (Object x : col) {
                if (x instanceof Map<?,?> m) {
                    String name = asString(m.get("name"));
                    String dates = null;
                    Object ds = m.get("dates");
                    if (ds instanceof Collection<?> cd) {
                        List<String> d = new ArrayList<>();
                        for (Object t : cd) d.add(asString(t));
                        dates = String.join(" - ", d);
                    }
                    if (name != null && dates != null) parts.add(name + " (" + dates + ")");
                    else if (name != null) parts.add(name);
                }
            }
            return String.join("; ", parts);
        }
        return null;
    }
}
