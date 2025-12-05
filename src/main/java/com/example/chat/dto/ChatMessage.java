package com.example.chat.dto;

import java.time.Instant;

public class ChatMessage {
    private String from;
    private String to;
    private String text;
    private Instant time;

    public ChatMessage() {}

    public ChatMessage(String from, String to, String text) {
        this.from = from;
        this.to = to;
        this.text = text;
        this.time = Instant.now();
    }

    public String getFrom() { return from; }
    public void setFrom(String from) { this.from = from; }
    public String getTo() { return to; }
    public void setTo(String to) { this.to = to; }
    public String getText() { return text; }
    public void setText(String text) { this.text = text; }
    public Instant getTime() { return time; }
    public void setTime(Instant time) { this.time = time; }
}
