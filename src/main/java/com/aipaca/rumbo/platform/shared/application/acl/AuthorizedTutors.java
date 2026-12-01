package com.aipaca.rumbo.platform.shared.application.acl;

import java.util.List;

/**
 * Contract for resolving authorized tutors of a student.
 */
public interface AuthorizedTutors {

    List<Long> findByStudentId(Long studentId);
}