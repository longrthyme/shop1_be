package com.example.mansclothes.socket;

import com.example.mansclothes.base.repo.UserRepo;
import com.example.mansclothes.base.service.impl.JwtServiceImpl;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.jsonwebtoken.ExpiredJwtException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.*;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class MyWebSocketHandler implements WebSocketHandler {

    // Lưu tất cả phiên WebSocket
    private static Set<WebSocketSession> sessions = Collections.synchronizedSet(new HashSet<>());

    // Mỗi user (username) có thể có nhiều phiên -> map username -> danh sách HandlerWsDto
    private static ConcurrentHashMap<String, List<HandlerWsDto>> mapWsDtos = new ConcurrentHashMap<>();

    // Danh sách user đang online (trên lý thuyết)
    private static List<String> activeUsers = Collections.synchronizedList(new ArrayList<>());

    private static final String DEFAULT_ADMIN = "admin"; // admin mặc định

    @Autowired
    private JwtServiceImpl jwtTokenUtil;

    @Autowired
    private UserRepo userRepository;

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        sessions.add(session);
        System.out.println("New client connected: " + session.getId());
    }

    /**
     * Kiểm tra user có phải admin không (dựa trên roleId = 1)
     */
    private boolean checkIfAdmin(String username) {
        return userRepository.findByUsername(username)
                .map(user -> user.getRole().getId() == 1)
                .orElse(false);
    }

    @Override
    public void handleMessage(WebSocketSession session, WebSocketMessage<?> message) throws Exception {
        if (!(message instanceof TextMessage)) {
            return;
        }

        String payload = ((TextMessage) message).getPayload();
        System.out.println("=== Handling WebSocket Message ===");
        System.out.println("Payload: " + payload);

        Map<String, Object> messageData = new ObjectMapper().readValue(payload, Map.class);
        String type = (String) messageData.get("type");
        String token = (String) messageData.get("token");
        String to = (String) messageData.get("to");
        String content = (String) messageData.get("content");

        String username;
        try {
            // Trích xuất username từ token, bắt ngoại lệ nếu token hết hạn
            username = jwtTokenUtil.extractSubject(token);
        } catch (ExpiredJwtException e) {
            System.err.println("Token hết hạn: " + e.getMessage());
            session.sendMessage(new TextMessage("{\"type\":\"ERROR\",\"message\":\"Token hết hạn.\"}"));
            session.close(CloseStatus.NOT_ACCEPTABLE);
            return;
        }
        System.out.println("Username: " + username);

        if ("CONNECT".equals(type)) {
            // Người dùng vừa kết nối
            HandlerWsDto handlerWsDto = new HandlerWsDto();
            handlerWsDto.setSession(session);
            handlerWsDto.setUsername(username);

            boolean isAdmin = checkIfAdmin(username);
            if (isAdmin) {
                // Gán role admin
                handlerWsDto.setRole("ROLE_ADMIN");

                // Gửi danh sách user hiện tại cho admin này
                session.sendMessage(new TextMessage(
                        "{\"type\":\"LIST_USERS\",\"users\":"
                                + new ObjectMapper().writeValueAsString(activeUsers) + "}"
                ));
            } else {
                // Gán role user, gán admin mặc định
                handlerWsDto.setRole("ROLE_USER");
                handlerWsDto.setAssignedAdmin(DEFAULT_ADMIN);

                // Thêm user vào danh sách user đang online (nếu chưa có)
                if (!activeUsers.contains(username)) {
                    activeUsers.add(username);

                    // Mỗi khi user mới connect, broadcast danh sách user cho tất cả admin
                    broadcastListUsersToAllAdmins();
                }
            }

            // Thêm HandlerWsDto vào mapWsDtos
            mapWsDtos.computeIfAbsent(username, k -> Collections.synchronizedList(new ArrayList<>()))
                    .add(handlerWsDto);


            sendNotificationToAll(List.of(username), "User " + username + " connected.");

            Map<String, Object> roleMsg = new HashMap<>();
            roleMsg.put("type", "ROLE");
            roleMsg.put("username", username);
            roleMsg.put("role", isAdmin ? "ADMIN" : "USER");
            session.sendMessage(new TextMessage(new ObjectMapper().writeValueAsString(roleMsg)));

        } else if ("MESSAGE".equals(type)) {
            List<HandlerWsDto> handlerList = mapWsDtos.get(username);
            if (handlerList == null || handlerList.isEmpty()) {
                return;
            }

            HandlerWsDto senderDto = handlerList.get(0); // Tạm lấy session đầu tiên
            System.out.println("=== Handling MESSAGE ===");
            System.out.println("Sender Role: " + senderDto.getRole());
            System.out.println("Message Content: " + content);

            if ("ROLE_USER".equals(senderDto.getRole())) {
                // User gửi tới admin mặc định
                sendMessageToAll(List.of(DEFAULT_ADMIN), username, content);

            } else if ("ROLE_ADMIN".equals(senderDto.getRole())) {
                // Admin gửi tới user cụ thể
                if (to != null && mapWsDtos.containsKey(to)) {
                    sendMessageToAll(List.of(to), username, content);
                } else {
                    session.sendMessage(new TextMessage(
                            "{\"type\":\"ERROR\",\"message\":\"User not found or 'to' is null.\"}"
                    ));
                    System.err.println("Error: User not found for admin " + username);

                }
            }

        } else if ("GET_USERS".equals(type)) {
            // Admin chủ động yêu cầu danh sách user
            if (checkIfAdmin(username)) {
                session.sendMessage(new TextMessage(
                        "{\"type\":\"LIST_USERS\",\"users\":"
                                + new ObjectMapper().writeValueAsString(activeUsers) + "}"
                ));
            } else {
                session.sendMessage(new TextMessage(
                        "{\"type\":\"ERROR\",\"message\":\"Only admin can GET_USERS\"}"
                ));
            }

        } else {
            // Xử lý các loại tin nhắn không xác định
            session.sendMessage(new TextMessage(
                    "{\"type\":\"ERROR\",\"message\":\"Unknown message type.\"}"
            ));
        }
    }

    /**
     * Khi WebSocket đóng
     */
    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws Exception {
        sessions.remove(session);

        // Xoá session trong mapWsDtos
        mapWsDtos.forEach((username, sessionsList) -> {
            sessionsList.removeIf(dto -> dto.getSession().getId().equals(session.getId()));

            // Nếu user không còn session nào, xoá hẳn khỏi map
            if (sessionsList.isEmpty()) {
                mapWsDtos.remove(username);
                // Đồng thời loại khỏi activeUsers
                activeUsers.remove(username);

                // Nếu user này là user -> broadcast admin
                // Hoặc có thể check role để broadcast. Tạm broadcast
                broadcastListUsersToAllAdmins();
            }
        });
    }

    @Override
    public void handleTransportError(WebSocketSession session, Throwable exception) throws Exception {
        System.err.println("Transport error for session: " + session.getId()
                + ", error: " + exception.getMessage());
        session.close(CloseStatus.SERVER_ERROR);
    }

    @Override
    public boolean supportsPartialMessages() {
        return false;
    }

    /**
     * Gửi tin nhắn "MESSAGE" tới 1 (hoặc nhiều) user
     */
    public void sendMessageToAll(List<String> usernames, String from, String content) throws Exception {
        for (String uname : usernames) {
            List<HandlerWsDto> sessionsList = mapWsDtos.get(uname);
            if (sessionsList != null) {
                for (HandlerWsDto userWs : sessionsList) {
                    if (userWs.getSession().isOpen()) {
                        String jsonMsg = "{\"type\":\"MESSAGE\",\"from\":\"" + from
                                + "\",\"to\":\"" + uname
                                + "\",\"content\":\"" + content + "\"}";
                        userWs.getSession().sendMessage(new TextMessage(jsonMsg));
                        System.out.println("Sending message to " + uname + " | Session list: " + mapWsDtos.get(uname));
                    }
                }
            }
        }
    }


    /**
     * Gửi 1 dạng "NOTIFICATION" tới 1 (hoặc nhiều) user
     */
    public void sendNotificationToAll(List<String> usernames, String content) throws Exception {
        for (String uname : usernames) {
            List<HandlerWsDto> sessionsList = mapWsDtos.get(uname);
            if (sessionsList != null) {
                for (HandlerWsDto userWs : sessionsList) {
                    if (userWs.getSession().isOpen()) {
                        userWs.getSession().sendMessage(new TextMessage(
                                "{\"type\":\"NOTIFICATION\",\"content\":\"" + content + "\"}"
                        ));
                    }
                }
            }
        }
    }

    /**
     * Khi user connect / disconnect, ta cập nhật danh sách user cho tất cả admin
     */
    private void broadcastListUsersToAllAdmins() {
        try {
            // Tạo JSON { "type":"LIST_USERS", "users":[...activeUsers...] }
            String jsonMsg = "{\"type\":\"LIST_USERS\",\"users\":"
                    + new ObjectMapper().writeValueAsString(activeUsers) + "}";
            // Gửi đến tất cả admin
            for (Map.Entry<String, List<HandlerWsDto>> entry : mapWsDtos.entrySet()) {
                List<HandlerWsDto> dtos = entry.getValue();
                for (HandlerWsDto dto : dtos) {
                    if ("ROLE_ADMIN".equals(dto.getRole()) && dto.getSession().isOpen()) {
                        dto.getSession().sendMessage(new TextMessage(jsonMsg));
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Tự xây dựng nếu muốn admin remote-logout user
     */
    public void sendMessageLogout(String username) throws Exception {
        List<HandlerWsDto> sessionsList = mapWsDtos.get(username);
        if (sessionsList != null) {
            for (HandlerWsDto userWs : sessionsList) {
                if (userWs.getSession().isOpen()) {
                    userWs.getSession().sendMessage(new TextMessage("{\"type\": \"LOGOUT\"}"));
                }
            }
        }
    }
}
