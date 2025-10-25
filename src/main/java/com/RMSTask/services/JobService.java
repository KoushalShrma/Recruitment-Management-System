package com.RMSTask.services;

import com.RMSTask.models.Job;
import com.RMSTask.models.User;
import com.RMSTask.repositories.JobRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class JobService {

    @Autowired
    private JobRepository jobRepository;

    public Job createJob(String title, String description, String companyName, User postedBy) {
        Job j = new Job();
        j.setTitle(title);
        j.setDescription(description);
        j.setCompanyName(companyName);
        j.setPostedOn(LocalDateTime.now());
        j.setTotalApplications(0);
        j.setPostedBy(postedBy);
        return jobRepository.save(j);
    }

    public Optional<Job> getJob(Long id) { return jobRepository.findById(id); }

    public List<Job> listJobs() { return jobRepository.findAll(); }

    public Optional<Job> applyToJob(Job job, User applicant) {
        if (job.getApplicants().add(applicant)) {
            job.setTotalApplications(job.getTotalApplications() + 1);
        }
        return Optional.of(jobRepository.save(job));
    }
}
