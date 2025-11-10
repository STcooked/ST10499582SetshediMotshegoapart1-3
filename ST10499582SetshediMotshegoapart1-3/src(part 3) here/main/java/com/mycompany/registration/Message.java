/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.registration;

import java.util.Random;

/**
 *
 * @author RC_Student_Lab
 */
public class Message {
    private static int messageCount = 0;
    private String messageId;
    private int messageNumber;
    private String recipient;
    private String content;
    private String messageHash;
    private String status;

    /** Standard constructor used when creating a brand new message */
    public Message(String recipient, String content) {
        this.content = content != null ? content : "";
        this.recipient = recipient != null ? recipient : "";
        this.messageNumber = ++messageCount;
        this.messageId = String.valueOf(1000000000 + new Random().nextInt(900000000));
        buildHashFromContent();
        this.status = "created";
    }

    
     
    public Message(String messageId, int messageNumber, String recipient, String content, String messageHash, String status) {
        this.messageId = messageId != null ? messageId : String.valueOf(1000000000 + new Random().nextInt(900000000));
        this.messageNumber = messageNumber;
        this.recipient = recipient != null ? recipient : "";
        this.content = content != null ? content : "";
        this.messageHash = messageHash != null ? messageHash : "";
        this.status = status != null ? status : "stored";

        if (messageNumber > Message.messageCount) {
            Message.messageCount = messageNumber;
        }
    }

    private void buildHashFromContent() {
        String[] words = this.content.trim().isEmpty() ? new String[0] : this.content.split("\\s+");
        String firstWord = words.length > 0 ? words[0] : "NA";
        String lastWord = words.length > 0 ? words[words.length - 1] : "NA";
        String idPrefix = (this.messageId.length() >= 2) ? this.messageId.substring(0, 2) : this.messageId;
        this.messageHash = (idPrefix + ":" + this.messageNumber + ":" + firstWord + lastWord).toUpperCase();
    }

    public boolean isValidMessageRecipient() {
        return recipient.matches("^\\+\\d{11,13}$");
    }

    public boolean isValidMessageLength() {
        return content.length() <= 250;
    }

    public int getExcessLength() {
        return content.length() > 250 ? content.length() - 250 : 0;
    }

    // Getters / setters
    public String getMessageId() { return messageId; }
    public int getMessageNumber() { return messageNumber; }
    public String getRecipient() { return recipient; }
    public String getContent() { return content; }
    public String getMessageHash() { return messageHash; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public static int getMessageCount() { return messageCount; }
}
