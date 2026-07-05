package com.jhulan.notification.api.repository;

import com.jhulan.notification.api.model.entity.Notification;
import com.jhulan.notification.api.model.enums.NotificationStatus;
import com.jhulan.notification.api.model.enums.NotificationType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * NotificationRepository — Data access layer for Notification entities.
 *
 * HOW SPRING DATA JPA REPOSITORIES WORK (know this cold for interviews):
 *
 * 1. You extend JpaRepository<EntityClass, PrimaryKeyType>
 * 2. Spring auto-generates the implementation at startup — you write ZERO SQL
 * 3. Method names follow a naming convention Spring understands:
 *    findBy{FieldName}     → WHERE field_name = ?
 *    findBy{Field1}And{Field2} → WHERE f1 = ? AND f2 = ?
 *    findBy{Field}OrderBy{Other}Desc → adds ORDER BY
 *
 * JpaRepository already gives you for free:
 *    save(entity)          → INSERT or UPDATE
 *    findById(id)          → SELECT WHERE id = ?
 *    findAll()             → SELECT all
 *    deleteById(id)        → DELETE WHERE id = ?
 *    count()               → SELECT COUNT(*)
 *    existsById(id)        → SELECT COUNT(*) > 0
 */
@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {

    /**
     * Find all notifications for a specific user, newest first.
     * Spring generates: SELECT * FROM notifications WHERE user_id = ? ORDER BY created_at DESC
     *
     * Returns a Page — this is PAGINATION:
     *   - Doesn't load ALL rows into memory
     *   - Caller passes Pageable(page=0, size=20) to get first 20 results
     *   - Essential for any real API — never return unbounded lists
     */
    Page<Notification> findByUserIdOrderByCreatedAtDesc(String userId, Pageable pageable);

    /**
     * Filter by status — used by the dashboard to show PENDING/FAILED notifications
     */
    Page<Notification> findByStatusOrderByCreatedAtDesc(NotificationStatus status, Pageable pageable);

    /**
     * Filter by type — used by the dashboard type filter
     */
    Page<Notification> findByTypeOrderByCreatedAtDesc(NotificationType type, Pageable pageable);

    /**
     * Find notifications that failed but haven't hit max retries yet.
     * The consumer uses this to pick up stuck notifications on restart.
     *
     * @Query with JPQL (Java Persistence Query Language):
     *   - Uses entity class name (Notification) not table name (notifications)
     *   - Uses field names (retryCount) not column names (retry_count)
     *   - :maxRetries is a named parameter bound via @Param
     */
    @Query("SELECT n FROM Notification n WHERE n.status = 'FAILED' AND n.retryCount < :maxRetries")
    List<Notification> findRetryableNotifications(@Param("maxRetries") int maxRetries);

    /**
     * Dashboard stats query — count by status
     * Used to show: Total: 100 | Delivered: 85 | Failed: 5 | Pending: 10
     */
    long countByStatus(NotificationStatus status);

    /**
     * Count by type — for dashboard charts
     */
    long countByType(NotificationType type);

    /**
     * Get all notifications for a user with a specific status
     * Useful for: "Show me all FAILED notifications for user X"
     */
    List<Notification> findByUserIdAndStatus(String userId, NotificationStatus status);
}
