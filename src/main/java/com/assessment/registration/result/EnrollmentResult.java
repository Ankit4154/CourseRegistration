package com.assessment.registration.result;

public record EnrollmentResult(EnrollmentStatus status, String message) {
    public boolean successful() {
        return status == EnrollmentStatus.ENROLLED || status == EnrollmentStatus.WAITLISTED;
    }
}
