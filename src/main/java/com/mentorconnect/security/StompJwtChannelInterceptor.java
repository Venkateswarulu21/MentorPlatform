package com.mentorconnect.security;

import lombok.RequiredArgsConstructor;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class StompJwtChannelInterceptor implements ChannelInterceptor {

    private final JwtService jwtService;
    private final UserDetailsService userDetailsService;

    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {
        StompHeaderAccessor accessor =
                MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);

        if (accessor != null && StompCommand.CONNECT.equals(accessor.getCommand())) {
            String authHeader = accessor.getFirstNativeHeader("Authorization");

            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                IllegalArgumentException ex =
                        new IllegalArgumentException("Missing or invalid Authorization header in STOMP CONNECT");
                ex.printStackTrace();
                throw ex;
            }

            String token = authHeader.substring(7).trim();
            if (token.isEmpty()) {
                IllegalArgumentException ex =
                        new IllegalArgumentException("Empty JWT token in STOMP CONNECT");
                ex.printStackTrace();
                throw ex;
            }

            try {
                String username = jwtService.extractUsername(token);
                if (username == null || username.isBlank()) {
                    throw new IllegalArgumentException("Subject missing in JWT token");
                }

                UserDetails userDetails = userDetailsService.loadUserByUsername(username);
                boolean isValid = username.equals(userDetails.getUsername())
                        && !jwtService.isTokenExpired(token);

                if (!isValid) {
                    throw new IllegalArgumentException("Invalid or expired JWT token in STOMP CONNECT");
                }

                UsernamePasswordAuthenticationToken authToken =
                        new UsernamePasswordAuthenticationToken(
                                userDetails, null, userDetails.getAuthorities());

                if (accessor.getUser() == null) {
                    accessor.setUser(authToken);
                }
                SecurityContextHolder.getContext().setAuthentication(authToken);
            } catch (IllegalArgumentException ex) {
                ex.printStackTrace();
                throw ex;
            } catch (Exception ex) {
                ex.printStackTrace();
                throw new IllegalArgumentException(
                        "JWT authentication failed in STOMP CONNECT: " + ex.getMessage(), ex);
            }
        }

        return message;
    }
}