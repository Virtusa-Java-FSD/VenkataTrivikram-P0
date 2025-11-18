import com.example.dao.FollowerDao;
import com.example.dao.NotificationDaoImpl;
import com.example.model.Follower;
import com.example.model.Notification;
import com.example.service.NotificationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class NotificationServiceTest {

    @Mock
    private NotificationDaoImpl notificationDao;

    @Mock
    private FollowerDao followerDao;

    @InjectMocks
    private NotificationService notificationService;

    private Notification pendingNotification;

    @BeforeEach
    void setUp() {
        pendingNotification = new Notification();
        pendingNotification.setStatus("PENDING");
        pendingNotification.setType("FOLLOW_REQUEST");
        pendingNotification.setFromUserId(1);
        pendingNotification.setToUserId(2);
        pendingNotification.setCreatedAt(new Timestamp(System.currentTimeMillis()));
    }

    @Test
    void testCreateFollowRequest_SelfFollowFails() {
        boolean result = notificationService.createFollowRequest(1, 1);
        assertFalse(result);
        verifyNoInteractions(notificationDao);
    }

    @Test
    void testCreateFollowRequest_AlreadyPendingFails() {
        when(notificationDao.existsPendingFollowRequest(1, 2)).thenReturn(true);

        boolean result = notificationService.createFollowRequest(1, 2);

        assertFalse(result);
        verify(notificationDao).existsPendingFollowRequest(1, 2);
        verify(notificationDao, never()).createNotification(any());
    }

    @Test
    void testCreateFollowRequest_Success() {
        when(notificationDao.existsPendingFollowRequest(1, 2)).thenReturn(false);
        when(notificationDao.createNotification(any())).thenReturn(true);

        boolean result = notificationService.createFollowRequest(1, 2);

        assertTrue(result);
        verify(notificationDao).createNotification(any());
    }

    @Test
    void testGetPendingRequestsForUser() {
        List<Notification> notifications = List.of(pendingNotification);
        when(notificationDao.getPendingNotificationsForUser(2)).thenReturn(notifications);

        List<Notification> result = notificationService.getPendingRequestsForUser(2);

        assertEquals(1, result.size());
        verify(notificationDao).getPendingNotificationsForUser(2);
    }

    @Test
    void testAcceptRequest_NotFound() {
        when(notificationDao.findById(1)).thenReturn(Optional.empty());
        assertFalse(notificationService.acceptRequest(1));
    }

    @Test
    void testAcceptRequest_InvalidStatusOrType() {
        Notification invalidNotif = new Notification();
        invalidNotif.setStatus("DENIED");
        invalidNotif.setType("FOLLOW_REQUEST");

        when(notificationDao.findById(1)).thenReturn(Optional.of(invalidNotif));
        assertFalse(notificationService.acceptRequest(1));
    }

    @Test
    void testAcceptRequest_FollowerCreationFails() {
        when(notificationDao.findById(1)).thenReturn(Optional.of(pendingNotification));
        when(followerDao.followUser(any(Follower.class))).thenReturn(false);

        boolean result = notificationService.acceptRequest(1);

        assertFalse(result);
        verify(followerDao).followUser(any(Follower.class));
        verify(notificationDao, never()).updateNotificationStatus(anyInt(), anyString());
    }

    @Test
    void testAcceptRequest_Success() {
        when(notificationDao.findById(1)).thenReturn(Optional.of(pendingNotification));
        when(followerDao.followUser(any(Follower.class))).thenReturn(true);
        when(notificationDao.updateNotificationStatus(1, "ACCEPTED")).thenReturn(true);

        boolean result = notificationService.acceptRequest(1);

        assertTrue(result);
        verify(notificationDao).updateNotificationStatus(1, "ACCEPTED");
    }

    @Test
    void testDenyRequest_NotFound() {
        when(notificationDao.findById(1)).thenReturn(Optional.empty());
        assertFalse(notificationService.denyRequest(1));
    }

    @Test
    void testDenyRequest_InvalidStatusOrType() {
        Notification invalidNotif = new Notification();
        invalidNotif.setStatus("ACCEPTED");
        invalidNotif.setType("FOLLOW_REQUEST");

        when(notificationDao.findById(1)).thenReturn(Optional.of(invalidNotif));
        assertFalse(notificationService.denyRequest(1));
    }

    @Test
    void testDenyRequest_Success() {
        when(notificationDao.findById(1)).thenReturn(Optional.of(pendingNotification));
        when(notificationDao.updateNotificationStatus(1, "DENIED")).thenReturn(true);

        boolean result = notificationService.denyRequest(1);

        assertTrue(result);
        verify(notificationDao).updateNotificationStatus(1, "DENIED");
    }
}