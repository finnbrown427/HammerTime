package nz.ac.canterbury.seng302.homehelper.unit.controller;

import nz.ac.canterbury.seng302.homehelper.controller.AgoraTokenController;
import nz.ac.canterbury.seng302.homehelper.entity.TokenRequest;

import io.agora.media.RtcTokenBuilder2;
import io.agora.media.RtcTokenBuilder2.Role;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedConstruction;
import org.springframework.http.ResponseEntity;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Tests for the AgoraTokenController class.
 * These tests cover token generation for different roles and error handling.
 * ChatGPT helped significantly with mocking the token behavior
 */
class AgoraTokenControllerTest {

    private MockedConstruction<RtcTokenBuilder2> construction;

    private AgoraTokenController newController(String appId, String appCert) {
        AgoraTokenController controller = new AgoraTokenController();
        ReflectionTestUtils.setField(controller, "appId", appId);
        ReflectionTestUtils.setField(controller, "appCertificate", appCert);
        return controller;
    }

    /**
     * Create a token request so it can be overridden in tests.
     * ChatGPT helped with this method
     */
    private TokenRequest req(String role, String channel, int uid, int hours) {
        return new TokenRequest() {
            @Override
            public String getRole() {
                return role;
            }

            @Override
            public String getChannelName() {
                return channel;
            }

            @Override
            public int getUid() {
                return uid;
            }

            @Override
            public int getExpireHours() {
                return hours;
            }
        };
    }

    @AfterEach
    void tearDown() {
        if (construction != null) construction.close();
    }

    @Test
    void generateToken_hostRole_returnsPublisherTokenAndPayload() {
        String appId = "app-id-123";
        String appCert = "app-cert-456";
        AgoraTokenController controller = newController(appId, appCert);

        String expectedToken = "tok_abc123";
        construction = mockConstruction(RtcTokenBuilder2.class, (mock, ctx) -> {
            when(mock.buildTokenWithUid(
                    anyString(), anyString(), anyString(), anyInt(),
                    eq(Role.ROLE_PUBLISHER), anyInt(), anyInt()
            )).thenReturn(expectedToken);
        });

        TokenRequest request = req("host", "myChannel", 42, 2);

        long beforeSec = System.currentTimeMillis() / 1000;

        ResponseEntity<?> resp = controller.generateToken(request);

        long afterSec = System.currentTimeMillis() / 1000;

        assertEquals(200, resp.getStatusCodeValue());
        @SuppressWarnings("unchecked")
        Map<String, Object> body = (Map<String, Object>) resp.getBody();
        assertNotNull(body);
        assertEquals(expectedToken, body.get("token"));
        assertEquals(appId, body.get("appId"));
        assertEquals("myChannel", body.get("channelName"));
        assertEquals(42, body.get("uid"));

        int expire = (Integer) body.get("expireTime");
        long minExpected = beforeSec + 2 * 3600;
        long maxExpected = afterSec + 2 * 3600;
        assertTrue(expire >= minExpected && expire <= maxExpected,
                "expireTime not in expected range");

        assertEquals(1, construction.constructed().size());
        RtcTokenBuilder2 builderMock = construction.constructed().get(0);
        verify(builderMock).buildTokenWithUid(
                eq(appId),
                eq(appCert),
                eq("myChannel"),
                eq(42),
                eq(Role.ROLE_PUBLISHER),
                anyInt(),
                anyInt()
        );
        verifyNoMoreInteractions(builderMock);
    }

    @Test
    void generateToken_nonHostRole_mapsToSubscriber() {
        AgoraTokenController controller = newController("aid", "cert");

        construction = mockConstruction(RtcTokenBuilder2.class, (mock, ctx) -> {
            when(mock.buildTokenWithUid(
                    anyString(), anyString(), anyString(), anyInt(),
                    eq(Role.ROLE_SUBSCRIBER), anyInt(), anyInt()
            )).thenReturn("tok_sub");
        });

        TokenRequest request = req("viewer", "ch", 7, 1);

        ResponseEntity<?> resp = controller.generateToken(request);

        assertEquals(200, resp.getStatusCodeValue());
        @SuppressWarnings("unchecked")
        Map<String, Object> body = (Map<String, Object>) resp.getBody();
        assertEquals("tok_sub", body.get("token"));

        RtcTokenBuilder2 builderMock = construction.constructed().get(0);
        verify(builderMock).buildTokenWithUid(
                anyString(), anyString(), anyString(), anyInt(),
                eq(Role.ROLE_SUBSCRIBER), anyInt(), anyInt()
        );
    }

    @Test
    void generateToken_builderThrows_returnsBadRequest() {
        AgoraTokenController controller = newController("aidX", "certY");

        construction = mockConstruction(RtcTokenBuilder2.class, (mock, ctx) -> {
            when(mock.buildTokenWithUid(anyString(), anyString(), anyString(), anyInt(),
                    any(Role.class), anyInt(), anyInt()))
                    .thenThrow(new RuntimeException("boom"));
        });

        TokenRequest request = req("host", "chan", 99, 1);

        ResponseEntity<?> resp = controller.generateToken(request);

        assertEquals(400, resp.getStatusCodeValue());
        @SuppressWarnings("unchecked")
        Map<String, String> body = (Map<String, String>) resp.getBody();
        assertNotNull(body);
        assertTrue(body.get("error").startsWith("Failed to generate token:"));
    }



}
