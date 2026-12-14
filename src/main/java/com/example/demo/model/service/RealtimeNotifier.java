package com.example.demo.model.service;

import com.example.demo.model.dto.Notification;
import com.example.demo.model.dto.SeatMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

@Component  
public class RealtimeNotifier {
    @Autowired
    private SimpMessagingTemplate messagingTemplate;  
    @TransactionalEventListener  
    public void sendSeats(SeatMessage message) {
        messagingTemplate.convertAndSend("/topic/seats", message);  
    }
    @TransactionalEventListener  
    public void sendNotification(Notification notification) {
        messagingTemplate.convertAndSendToUser(notification.to(), "/queue/notifications", notification);  
    }
}
