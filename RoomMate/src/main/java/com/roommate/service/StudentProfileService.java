package com.roommate.service;

import com.roommate.entity.StudentProfile;
import com.roommate.entity.User;
import com.roommate.repository.StudentProfileRepository;
import com.roommate.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class StudentProfileService {

    private final StudentProfileRepository studentProfileRepository;
    private final UserRepository userRepository;

    public StudentProfileService(StudentProfileRepository studentProfileRepository,
                                 UserRepository userRepository) {
        this.studentProfileRepository = studentProfileRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public StudentProfile getOrCreateProfile(User student) {
        return studentProfileRepository.findByUserId(student.getId())
                .orElseGet(() -> {
                    StudentProfile profile = new StudentProfile();
                    profile.setUser(student);
                    return studentProfileRepository.save(profile);
                });
    }

    public Optional<StudentProfile> findByUserId(Long userId) {
        return studentProfileRepository.findByUserId(userId);
    }

    @Transactional
    public StudentProfile updateProfile(User student,
                                        String fullName,
                                        String phone,
                                        String university,
                                        Integer age,
                                        String gender,
                                        Integer monthlyBudget,
                                        String preferredLocation,
                                        String bio) {
        student.setFullName(fullName.trim());
        student.setPhone(phone.trim());
        userRepository.save(student);

        StudentProfile profile = getOrCreateProfile(student);
        profile.setUniversity(cleanText(university));
        profile.setAge(age);
        profile.setGender(cleanText(gender));
        profile.setMonthlyBudget(monthlyBudget);
        profile.setPreferredLocation(cleanText(preferredLocation));
        profile.setBio(cleanText(bio));

        return studentProfileRepository.save(profile);
    }

    private String cleanText(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        return value.trim();
    }
}
