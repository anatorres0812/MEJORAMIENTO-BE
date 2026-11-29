package pe.edu.vallegrande.vgmsgestionacademica.service;

import java.util.Map;

/**
 * Bulk synchronisation of User accounts from the Student and Teacher tables.
 * Separated from {@link UserService} so CRUD operations and sync have
 * independent reasons to change.
 */
public interface UserSyncService {
    Map<String, Object> synchronize();
}
