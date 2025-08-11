//package nz.ac.canterbury.seng302.homehelper.unit.controller;
//
//import io.agora.media.RtcTokenBuilder2;
//import nz.ac.canterbury.seng302.homehelper.controller.AgoraTokenController;
//import nz.ac.canterbury.seng302.homehelper.entity.TokenRequest;
//import org.assertj.core.api.MapAssert;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//import org.junit.jupiter.api.extension.ExtendWith;
//import org.mockito.InjectMocks;
//import org.mockito.MockedStatic;
//import org.mockito.Mockito;
//import org.mockito.junit.jupiter.MockitoExtension;
//import org.springframework.http.ResponseEntity;
//import org.springframework.test.util.ReflectionTestUtils;
//
//import java.util.Map;
//
//import static org.assertj.core.api.Assertions.assertThat;
//
//@ExtendWith(MockitoExtension.class)
//public class AgoraControllerTest {
//
//    @InjectMocks
//    private AgoraTokenController controller;
//
//    @BeforeEach
//    void setup() {
//        // Set the private fields that would normally be injected by Spring
//        ReflectionTestUtils.setField(controller, "appId", "test-app-id");
//        ReflectionTestUtils.setField(controller, "appCertificate", "test-app-certificate");
//    }
//
//    @Test
//    void generateToken_postRequest_validToken() {
//        // Arrange
//        TokenRequest request = new TokenRequest();
//        request.setChannelName("testChannel");
//        request.setUid(123);
//        request.setRole("host");
//        request.setExpireHours(1);
//
//        // Use try-with-resources to properly close the MockedStatic
//        try (MockedStatic<RtcTokenBuilder2> mockedStatic = Mockito.mockStatic(RtcTokenBuilder2.class)) {
//            // Mock the static builder to return a predictable token
//            RtcTokenBuilder2 mockBuilder = Mockito.mock(RtcTokenBuilder2.class);
//            mockedStatic.when(RtcTokenBuilder2::new).thenReturn(mockBuilder);
//            Mockito.when(mockBuilder.buildTokenWithUid(
//                    Mockito.anyString(),
//                    Mockito.anyString(),
//                    Mockito.anyString(),
//                    Mockito.anyInt(),
//                    Mockito.any(RtcTokenBuilder2.Role.class),
//                    Mockito.anyInt(),
//                    Mockito.anyInt()
//            )).thenReturn("mocked-token");
//
//            // Act
//            ResponseEntity<?> response = controller.generateToken(request);
//
//            // Assert
//            assertThat(response.getStatusCode().is2xxSuccessful()).isTrue();
//            Map<?, ?> body = (Map<?, ?>) response.getBody();
//            MapAssert<?, ?> mapAssert = assertThat(body).containsKeys("token", "appId", "channelName", "uid", "expireTime");
//            assertThat(body.get("token")).isEqualTo("mocked-token");
//            assertThat(body.get("appId")).isEqualTo("test-app-id");
//            assertThat(body.get("channelName")).isEqualTo("testChannel");
//            assertThat(body.get("uid")).isEqualTo(123);
//        }
//    }
//
//    @Test
//    void generateTokenGet_getRequest_validToken() {
//        // Use try-with-resources to properly close the MockedStatic
//        try (MockedStatic<RtcTokenBuilder2> mockedStatic = Mockito.mockStatic(RtcTokenBuilder2.class)) {
//            // Mock the static builder to return a predictable token
//            RtcTokenBuilder2 mockBuilder = Mockito.mock(RtcTokenBuilder2.class);
//            mockedStatic.when(RtcTokenBuilder2::new).thenReturn(mockBuilder);
//            Mockito.when(mockBuilder.buildTokenWithUid(
//                    Mockito.anyString(),
//                    Mockito.anyString(),
//                    Mockito.anyString(),
//                    Mockito.anyInt(),
//                    Mockito.any(RtcTokenBuilder2.Role.class),
//                    Mockito.anyInt(),
//                    Mockito.anyInt()
//            )).thenReturn("mocked-token-get");
//
//            // Act
//            ResponseEntity<?> response = controller.generateTokenGet("channelX", 456, "audience", 2);
//
//            // Assert
//            assertThat(response.getStatusCode().is2xxSuccessful()).isTrue();
//            Map<?, ?> body = (Map<?, ?>) response.getBody();
//            assertThat(body).containsKeys("token", "appId", "channelName", "uid", "expireTime");
//            assertThat(body.get("token")).isEqualTo("mocked-token-get");
//            assertThat(body.get("appId")).isEqualTo("test-app-id");
//            assertThat(body.get("channelName")).isEqualTo("channelX");
//            assertThat(body.get("uid")).isEqualTo(456);
//        }
//    }
//}
