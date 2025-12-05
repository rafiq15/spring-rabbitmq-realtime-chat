package com.example.chat.dto;

public class CallSignal {
    private String type; // "offer", "answer", "ice-candidate", "call-request", "call-accept", "call-reject", "call-end"
    private String from;
    private String to;
    private Object data; // SDP or ICE candidate data
    
    public CallSignal() {}
    
    public CallSignal(String type, String from, String to, Object data) {
        this.type = type;
        this.from = from;
        this.to = to;
        this.data = data;
    }
    
    public String getType() {
        return type;
    }
    
    public void setType(String type) {
        this.type = type;
    }
    
    public String getFrom() {
        return from;
    }
    
    public void setFrom(String from) {
        this.from = from;
    }
    
    public String getTo() {
        return to;
    }
    
    public void setTo(String to) {
        this.to = to;
    }
    
    public Object getData() {
        return data;
    }
    
    public void setData(Object data) {
        this.data = data;
    }
}
