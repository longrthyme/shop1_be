package com.example.mansclothes.socket;

import lombok.Getter;
import lombok.Setter;
import org.springframework.web.socket.WebSocketSession;

@Getter
@Setter
public class HandlerWsDto {
    private WebSocketSession session;
    private String username;
    private String role; // "ROLE_ADMIN" hoặc "ROLE_USER"
    private String assignedAdmin; // Dành cho User
}
