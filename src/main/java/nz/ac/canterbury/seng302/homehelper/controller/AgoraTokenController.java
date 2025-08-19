package nz.ac.canterbury.seng302.homehelper.controller;

import io.agora.media.RtcTokenBuilder2;
import io.agora.media.RtcTokenBuilder2.Role;
import nz.ac.canterbury.seng302.homehelper.entity.TokenRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Controller for generating Agora tokens.
 * This controller handles requests to generate tokens for Agora's real-time communication services.
 */
@RestController
@RequestMapping("/api/agora")
public class AgoraTokenController {

    @Value("${agora.app.id}")
    private String appId;

    @Value("${agora.app.certificate}")
    private String appCertificate;

    /**
     * Creates a new instance of RtcTokenBuilder2.
     * This method is used to generate Agora tokens.
     *
     * @return A new instance of RtcTokenBuilder2.
     */
    RtcTokenBuilder2 newBuilder() { return new RtcTokenBuilder2(); }

    /**
     * Generates an Agora token based on the provided request.
     * The token is valid for the specified number of hours.
     *
     * @param request The request containing channel name, UID, role, and expiration time in hours.
     * @return A response entity containing the generated token and other details.
     */
    @PostMapping("/token")
    public ResponseEntity<?> generateToken(@RequestBody TokenRequest request) {
        try {
            // Calculate expiration time (current time + requested hours)
            int expireTimeInSeconds = (int) (System.currentTimeMillis() / 1000) + (request.getExpireHours() * 3600);

            Role role = request.getRole().equals("host") ? Role.ROLE_PUBLISHER : Role.ROLE_SUBSCRIBER;

            // Generate token
            RtcTokenBuilder2 token = newBuilder();
            String result = token.buildTokenWithUid(
                    appId,
                    appCertificate,
                    request.getChannelName(),
                    request.getUid(),
                    role,
                    expireTimeInSeconds,
                    expireTimeInSeconds
            );


            Map<String, Object> response = new HashMap<>();
            response.put("token", result);
            response.put("appId", appId);
            response.put("channelName", request.getChannelName());
            response.put("uid", request.getUid());
            response.put("expireTime", expireTimeInSeconds);

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Failed to generate token: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    /**
     * Generates an Agora token using GET parameters.
     * This is a convenience method for testing or quick access.
     *
     * @param channelName The name of the channel.
     * @param uid         The user ID (default is 0).
     * @param role        The role of the user (default is "audience").
     * @param expireHours The expiration time in hours (default is 24).
     * @return A response entity containing the generated token and other details.
     */
    @GetMapping("/token")
    public ResponseEntity<?> generateTokenGet(
            @RequestParam String channelName,
            @RequestParam(defaultValue = "0") int uid,
            @RequestParam(defaultValue = "audience") String role,
            @RequestParam(defaultValue = "24") int expireHours) {

        TokenRequest request = new TokenRequest();
        request.setChannelName(channelName);
        request.setUid(uid);
        request.setRole(role);
        request.setExpireHours(expireHours);

        return generateToken(request);
    }
}