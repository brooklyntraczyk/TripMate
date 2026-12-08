package __ps_5.group_planner.trip.service.announcement;

import __ps_5.group_planner.annoucements.entity.Announcement;
import __ps_5.group_planner.annoucements.repository.AnnouncementRepository;
import __ps_5.group_planner.annoucements.socket.AnnouncementSocket;
import jakarta.websocket.RemoteEndpoint;
import jakarta.websocket.Session;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.IOException;
import java.lang.reflect.Field;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AnnouncementSocketSystemTest {

    @Mock
    private AnnouncementRepository announcementRepository;

    @Mock
    private Session session1;

    @Mock
    private Session session2;

    @Mock
    private RemoteEndpoint.Basic basic1;

    @Mock
    private RemoteEndpoint.Basic basic2;

    private AnnouncementSocket socket;
    private Map<String, Object> props1;
    private Map<String, Object> props2;

    @BeforeEach
    void setUp() throws Exception {
        clearStaticMaps();
        socket = new AnnouncementSocket();
        props1 = new ConcurrentHashMap<>();
        props2 = new ConcurrentHashMap<>();
        lenient().when(session1.getUserProperties()).thenReturn(props1);
        lenient().when(session2.getUserProperties()).thenReturn(props2);
        lenient().when(session1.getBasicRemote()).thenReturn(basic1);
        lenient().when(session2.getBasicRemote()).thenReturn(basic2);
    }

    @AfterEach
    void tearDown() throws Exception {
        clearStaticMaps();
    }

    // Test Origin: AI-Assisted (Tool: Gemini 3.8 Flash on Antigravity)
    @Test
    void whenSessionOpensWithRepositoryHistory_thenSendsHistoryPayload() throws IOException {
        Announcement a = new Announcement();
        a.setId(1L);
        a.setTitle("Trail Update");
        a.setContent("Main ridge trail is open");
        a.setCreatedAt(LocalDateTime.of(2026, 12, 7, 12, 0));

        props1.put("username", "alice");
        props1.put("announcementRepository", announcementRepository);
        when(announcementRepository.findAll()).thenReturn(List.of(a));

        socket.onOpen(session1);

        ArgumentCaptor<String> sentCaptor = ArgumentCaptor.forClass(String.class);
        verify(basic1).sendText(sentCaptor.capture());
        String json = sentCaptor.getValue();
        assertTrue(json.contains("\"action\":\"HISTORY\""));
        assertTrue(json.contains("Trail Update"));
    }

    // Test Origin: AI-Assisted (Tool: Gemini 3.8 Flash on Antigravity)
    @Test
    void whenHistoryLookupFailsOrRepositoryMissing_thenSendsEmptyHistoryFallback() throws IOException {
        props1.put("username", "bob");
        props1.put("announcementRepository", announcementRepository);
        when(announcementRepository.findAll()).thenThrow(new RuntimeException("DB unavailable"));

        socket.onOpen(session1);

        verify(basic1).sendText("{\"action\":\"HISTORY\",\"data\":[]}");

        props2.put("username", "charlie");
        socket.onOpen(session2);

        verify(basic2).sendText("{\"action\":\"HISTORY\",\"data\":[]}");
    }

    // Test Origin: AI-Assisted (Tool: Gemini 3.8 Flash on Antigravity)
    @Test
    void whenReceivingMessagesAndClosingSessions_thenTracksAndRemovesKnownSessionsCleanly() throws IOException {
        props1.put("username", "dana");
        props1.put("announcementRepository", announcementRepository);
        when(announcementRepository.findAll()).thenReturn(List.of());

        socket.onOpen(session1);
        socket.onMessage("ping", session1);
        socket.onMessage("orphan message", session2);

        socket.onClose(session2);
        AnnouncementSocket.broadcastToAll(Map.of("action", "NEW", "title", "Alert"));
        verify(basic1).sendText(argThat(msg -> msg.contains("Alert")));

        socket.onClose(session1);
        clearInvocations(basic1);

        AnnouncementSocket.broadcastToAll(Map.of("action", "NEW", "title", "AfterClose"));
        verify(basic1, never()).sendText(anyString());
    }

    // Test Origin: AI-Assisted (Tool: Gemini 3.8 Flash on Antigravity)
    @Test
    void whenBroadcasting_thenHandlesSessionIoExceptionAndSerializationFailureGracefully() throws IOException {
        props1.put("username", "evan");
        props1.put("announcementRepository", announcementRepository);
        props2.put("username", "fiona");
        props2.put("announcementRepository", announcementRepository);
        when(announcementRepository.findAll()).thenReturn(List.of());

        socket.onOpen(session1);
        socket.onOpen(session2);
        clearInvocations(basic1, basic2);

        doThrow(new IOException("Broken pipe")).when(basic1).sendText(anyString());

        assertDoesNotThrow(() -> AnnouncementSocket.broadcastToAll(Map.of("event", "UPDATE")));
        verify(basic1, times(1)).sendText(anyString());
        verify(basic2, times(1)).sendText(anyString());

        Object badPayload = new Object() {
            @SuppressWarnings("unused")
            public Object getBoom() {
                throw new IllegalStateException("Serialization boom");
            }
        };
        assertDoesNotThrow(() -> AnnouncementSocket.broadcastToAll(badPayload));
    }

    @SuppressWarnings("unchecked")
    private void clearStaticMaps() throws Exception {
        Field sMapField = AnnouncementSocket.class.getDeclaredField("sessionUsernameMap");
        sMapField.setAccessible(true);
        ((Map<Session, String>) sMapField.get(null)).clear();

        Field uMapField = AnnouncementSocket.class.getDeclaredField("usernameSessionMap");
        uMapField.setAccessible(true);
        ((Map<String, Session>) uMapField.get(null)).clear();
    }
}