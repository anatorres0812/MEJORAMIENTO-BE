package pe.edu.vallegrande.vgmsgestionacademica.service;

import pe.edu.vallegrande.vgmsgestionacademica.model.Teacher;

/**
 * Keeps the User account for a Teacher in sync with changes to the Teacher entity.
 *
 * <p>Called by {@code TeacherServiceImpl} on every lifecycle transition so that
 * the User credential store always reflects the current state of the Teacher
 * record: a new Teacher gets an account, a renamed Teacher gets an updated
 * username, and a deleted or restored Teacher gets their account deactivated or
 * reactivated accordingly.</p>
 */
public interface UserTeacherSyncService {

    /** Creates or updates the User account linked to the given Teacher. */
    void synchronize(Teacher teacher);

    /** Updates the User username when the Teacher email changes. */
    void updateUsername(String previousEmail, Teacher teacher);

    /** Deactivates the User account when the Teacher is soft-deleted. */
    void deactivate(Teacher teacher);

    /** Reactivates the User account when the Teacher is restored. */
    void reactivate(Teacher teacher);
}
