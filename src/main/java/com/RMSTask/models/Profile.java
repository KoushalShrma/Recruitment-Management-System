package com.RMSTask.models;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Profile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long profileId;

    @OneToOne
    @JoinColumn(name = "applicant_id")
    private User applicant;

    private String resumeFileAddress;

    private String skills;
    private String education;
    private String experience;
    private String name;
    private String email;
    private String phone;
}
