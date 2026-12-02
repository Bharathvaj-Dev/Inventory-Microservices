package inventory.notification.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import inventory.notification.entity.Alert;

public interface AlertRepository extends JpaRepository<Alert, Long> {

    Optional<Alert> findByEventId(String eventId);

    @Modifying
    @Query("UPDATE Alert a SET a.isRead = true WHERE a.isRead = false")
    int markAllAsRead();
}
