package com.example.mansclothes.endpoint;

import com.example.mansclothes.socket.MyWebSocketHandler;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

@RestController
@RequestMapping("socket")
@RequiredArgsConstructor
public class SocketController {
    private final MyWebSocketHandler myWebSocketHandler;
    @GetMapping
    public ResponseEntity<String> send(@RequestAttribute String username) throws Exception {
        List<String> users = List.of(username);
        return ResponseEntity.ok("Hello World");
    }
}
