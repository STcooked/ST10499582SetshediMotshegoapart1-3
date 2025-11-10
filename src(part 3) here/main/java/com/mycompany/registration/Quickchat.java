/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.registration;

import java.util.ArrayList;
import javax.swing.JOptionPane;
import javax.swing.JFrame;
import java.io.BufferedWriter;
import java.io.BufferedReader;
import java.io.FileReader;
import javax.swing.SwingUtilities;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;


public class Quickchat {
    private ArrayList<Message> sentMessages = new ArrayList<>();
    private ArrayList<Message> discardedMessages = new ArrayList<>();
    private ArrayList<Message> storedMessages = new ArrayList<>();
    private int totalSent = 0;
    private int totalDiscarded = 0;
    private String currentUser;
    private String MESSAGES_FILE = "messages.json";
    private int messageLimit = -1;
    private JFrame parentFrame;

    public Quickchat() {
        currentUser = Registration.getUserName();
        System.out.println("Quickchat initialized for user: " + currentUser);
        parentFrame = new JFrame("Quickchat");
        parentFrame.setSize(1, 1);
        parentFrame.setLocationRelativeTo(null);
        parentFrame.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
    }

    public void start() {
        if (currentUser == null || currentUser.isEmpty()) {
            System.out.println("Error: No user logged in.");
            SwingUtilities.invokeLater(() -> {
                parentFrame.toFront();
                parentFrame.requestFocus();
                JOptionPane.showMessageDialog(parentFrame, "Error: You must be logged in to use Quickchat.", "Error", JOptionPane.ERROR_MESSAGE);
                parentFrame.dispose();
            });
            return;
        }

        SwingUtilities.invokeLater(() -> {
            parentFrame.toFront();
            parentFrame.requestFocus();
            JOptionPane.showMessageDialog(parentFrame, "Welcome to quickchat.", "Quickchat", JOptionPane.INFORMATION_MESSAGE);

            String input = JOptionPane.showInputDialog(parentFrame, "How many messages do you want to send?", "Message Limit", JOptionPane.QUESTION_MESSAGE);
            if (input == null || input.trim().isEmpty()) {
                JOptionPane.showMessageDialog(parentFrame, "No input provided. Exiting.", "Error", JOptionPane.ERROR_MESSAGE);
                parentFrame.dispose();
                return;
            }
            try {
                messageLimit = Integer.parseInt(input);
                if (messageLimit <= 0) {
                    JOptionPane.showMessageDialog(parentFrame, "Please enter a valid number of messages.", "Error", JOptionPane.ERROR_MESSAGE);
                    parentFrame.dispose();
                    return;
                }
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(parentFrame, "Invalid number entered!", "Error", JOptionPane.ERROR_MESSAGE);
                parentFrame.dispose();
                return;
            }

            boolean running = true;
            while (running) {
                String menu = "Please select an option:\n"
                        + "1) Send messages\n"
                        + "2) Show sender & recipient for sent messages\n"
                        + "3) Display the longest sent message\n"
                        + "4) Search messages by message ID\n"
                        + "5) Search all messages for a recipient\n"
                        + "6) Delete a message using message hash\n"
                        + "7) Display full report of sent messages\n"
                        + "8) Load stored messages from file\n"
                        + "9) Quit";
                String choice = JOptionPane.showInputDialog(parentFrame, menu, "Menu", JOptionPane.QUESTION_MESSAGE);
                if (choice == null) {
                    running = false;
                    continue;
                }

                switch (choice) {
                    case "1":
                        sendMessages();
                        break;
                    case "2":
                        displaySenderRecipientOfSent();
                        break;
                    case "3":
                        displayLongestMessage();
                        break;
                    case "4":
                        searchByMessageId();
                        break;
                    case "5":
                        searchByRecipient();
                        break;
                    case "6":
                        deleteByHash();
                        break;
                    case "7":
                        displayReport();
                        break;
                    case "8":
                        loadStoredMessagesFromFile();
                        break;
                    case "9":
                        JOptionPane.showMessageDialog(parentFrame, "Thank you for using Quickchat. Goodbye!", "Quickchat", JOptionPane.INFORMATION_MESSAGE);
                        running = false;
                        break;
                    default:
                        JOptionPane.showMessageDialog(parentFrame, "Invalid option. Please select 1-9.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
            parentFrame.dispose();
        });
    }

    private void sendMessages() {
        if (totalSent + totalDiscarded >= messageLimit) {
            JOptionPane.showMessageDialog(parentFrame, "Message limit of " + messageLimit + " reached.", "Limit Reached", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int count = messageLimit - (totalSent + totalDiscarded);
        for (int i = 0; i < count; i++) {
            String recipient = JOptionPane.showInputDialog(parentFrame, "Enter recipient (Message " + (i + 1) + " of " + count + "):", "Recipient", JOptionPane.QUESTION_MESSAGE);
            if (recipient == null || recipient.trim().isEmpty()) {
                JOptionPane.showMessageDialog(parentFrame, "Recipient cannot be empty.", "Error", JOptionPane.ERROR_MESSAGE);
                break;
            }

            String content = JOptionPane.showInputDialog(parentFrame, "Enter message (Message " + (i + 1) + " of " + count + "):", "Message", JOptionPane.QUESTION_MESSAGE);
            if (content == null || content.trim().isEmpty()) {
                JOptionPane.showMessageDialog(parentFrame, "Message content cannot be empty.", "Error", JOptionPane.ERROR_MESSAGE);
                break;
            }

            Message m = new Message(recipient.trim(), content);

            if (!m.isValidMessageLength()) {
                JOptionPane.showMessageDialog(parentFrame, "Message exceeds 250 characters by " + m.getExcessLength() + ", please reduce size.", "Error", JOptionPane.ERROR_MESSAGE);
                i--;
                continue;
            }

            if (!m.isValidMessageRecipient()) {
                JOptionPane.showMessageDialog(parentFrame, "Invalid recipient format. Must be + followed by 11-13 digits.", "Error", JOptionPane.ERROR_MESSAGE);
                i--;
                continue;
            }

            String[] options = {"Send message", "Disregard Message", "Store Message to send later"};
            int choice = JOptionPane.showOptionDialog(parentFrame,
                    "What would you like to do with this message?",
                    "Message Options",
                    JOptionPane.DEFAULT_OPTION,
                    JOptionPane.QUESTION_MESSAGE,
                    null,
                    options,
                    options[0]);

            JSONObject json = new JSONObject();
            json.put("messageId", m.getMessageId());
            json.put("messageNumber", m.getMessageNumber());
            json.put("sender", currentUser);
            json.put("recipient", m.getRecipient());
            json.put("message", m.getContent());
            json.put("hash", m.getMessageHash());

            switch (choice) {
                case 0: // send
                    m.setStatus("sent");
                    sentMessages.add(m);
                    totalSent++;
                    json.put("status", "sent");
                    saveMessageToFile(json);
                    JOptionPane.showMessageDialog(parentFrame, "Message successfully sent.", "Success", JOptionPane.INFORMATION_MESSAGE);
                    break;
                case 1: // disregard
                    m.setStatus("discarded");
                    discardedMessages.add(m);
                    totalDiscarded++;
                    JOptionPane.showMessageDialog(parentFrame, "Message disregarded.", "Disregard", JOptionPane.INFORMATION_MESSAGE);
                    break;
                case 2: // store
                    m.setStatus("stored");
                    storedMessages.add(m);
                    json.put("status", "stored");
                    saveMessageToFile(json);
                    JOptionPane.showMessageDialog(parentFrame, "Message successfully stored.", "Success", JOptionPane.INFORMATION_MESSAGE);
                    break;
                default:
                    // user closed dialog: treat as disregarded
                    m.setStatus("discarded");
                    discardedMessages.add(m);
                    totalDiscarded++;
                    break;
            }

            String details = String.format(
                    "Message Details:\nID: %s\nNumber: %d\nHash: %s\nSender: %s\nRecipient: %s\nMessage: %s\nStatus: %s",
                    m.getMessageId(),
                    m.getMessageNumber(),
                    m.getMessageHash(),
                    currentUser != null ? currentUser : "Unknown",
                    m.getRecipient(),
                    m.getContent(),
                    m.getStatus());
            JOptionPane.showMessageDialog(parentFrame, details, "Message Details", JOptionPane.INFORMATION_MESSAGE);
        }

        JOptionPane.showMessageDialog(parentFrame, "Total messages sent: " + totalSent, "Summary", JOptionPane.INFORMATION_MESSAGE);
        if (totalDiscarded > 0) {
            JOptionPane.showMessageDialog(parentFrame, "Total messages discarded: " + totalDiscarded, "Summary", JOptionPane.INFORMATION_MESSAGE);
        }
        JOptionPane.showMessageDialog(parentFrame, "Total messages created: " + Message.getMessageCount(), "Summary", JOptionPane.INFORMATION_MESSAGE);
    }

    private void displaySenderRecipientOfSent() {
        if (sentMessages.isEmpty()) {
            JOptionPane.showMessageDialog(parentFrame, "No sent messages to display.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        StringBuilder sb = new StringBuilder();
        for (Message m : sentMessages) {
            sb.append(String.format("Sender: %s | Recipient: %s\n", currentUser != null ? currentUser : "Unknown", m.getRecipient()));
        }
        JOptionPane.showMessageDialog(parentFrame, sb.toString(), "Senders & Recipients", JOptionPane.INFORMATION_MESSAGE);
    }

    private void displayLongestMessage() {
        if (sentMessages.isEmpty()) {
            JOptionPane.showMessageDialog(parentFrame, "No sent messages available.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        Message longest = sentMessages.get(0);
        for (Message m : sentMessages) {
            if (m.getContent().length() > longest.getContent().length()) {
                longest = m;
            }
        }
        String out = String.format("Longest Message (length %d):\nRecipient: %s\nMessage: %s",
                longest.getContent().length(), longest.getRecipient(), longest.getContent());
        JOptionPane.showMessageDialog(parentFrame, out, "Longest Message", JOptionPane.INFORMATION_MESSAGE);
    }

    private void searchByMessageId() {
        String id = JOptionPane.showInputDialog(parentFrame, "Enter message ID to search for:", "Search by ID", JOptionPane.QUESTION_MESSAGE);
        if (id == null || id.trim().isEmpty()) return;
        Message found = findMessageById(id.trim());
        if (found != null) {
            String out = String.format("Found message:\nID: %s\nRecipient: %s\nMessage: %s\nStatus: %s",
                    found.getMessageId(), found.getRecipient(), found.getContent(), found.getStatus());
            JOptionPane.showMessageDialog(parentFrame, out, "Search Result", JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(parentFrame, "No message found with ID: " + id, "Not found", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private Message findMessageById(String id) {
        for (Message m : sentMessages) if (m.getMessageId().equals(id)) return m;
        for (Message m : storedMessages) if (m.getMessageId().equals(id)) return m;
        for (Message m : discardedMessages) if (m.getMessageId().equals(id)) return m;
        return null;
    }

    private void searchByRecipient() {
        String recipient = JOptionPane.showInputDialog(parentFrame, "Enter recipient number (e.g. +271234567890):", "Search by Recipient", JOptionPane.QUESTION_MESSAGE);
        if (recipient == null || recipient.trim().isEmpty()) return;
        StringBuilder sb = new StringBuilder();
        for (Message m : sentMessages) {
            if (m.getRecipient().equals(recipient.trim())) {
                sb.append(m.getContent()).append("\n");
            }
        }
        for (Message m : storedMessages) {
            if (m.getRecipient().equals(recipient.trim())) {
                sb.append(m.getContent()).append("\n");
            }
        }
        if (sb.length() == 0) {
            JOptionPane.showMessageDialog(parentFrame, "No messages found for recipient: " + recipient, "Search Result", JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(parentFrame, sb.toString(), "Messages for " + recipient, JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void deleteByHash() {
        String hash = JOptionPane.showInputDialog(parentFrame, "Enter message hash to delete:", "Delete by Hash", JOptionPane.QUESTION_MESSAGE);
        if (hash == null || hash.trim().isEmpty()) return;
        boolean removed = removeMessageByHashFromList(sentMessages, hash.trim());
        removed = removed || removeMessageByHashFromList(storedMessages, hash.trim());
        removed = removed || removeMessageByHashFromList(discardedMessages, hash.trim());
        boolean fileRemoved = removeMessageByHashFromFile(hash.trim());
        if (removed || fileRemoved) {
            JOptionPane.showMessageDialog(parentFrame, "Message with hash " + hash + " successfully deleted.", "Deleted", JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(parentFrame, "No message found with hash: " + hash, "Not found", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private boolean removeMessageByHashFromList(ArrayList<Message> list, String hash) {
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).getMessageHash().equalsIgnoreCase(hash)) {
                list.remove(i);
                return true;
            }
        }
        return false;
    }

    
     
    private boolean removeMessageByHashFromFile(String hashToRemove) {
        File f = new File(MESSAGES_FILE);
        if (!f.exists()) return false;
        ArrayList<String> keep = new ArrayList<>();
        boolean removed = false;
        try (BufferedReader reader = new BufferedReader(new FileReader(f))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String hash = extractJsonStringValue(line, "hash");
                if (hash != null && hash.equalsIgnoreCase(hashToRemove)) {
                    removed = true;
                    continue; 
                }
                keep.add(line);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(parentFrame, "Error reading messages file: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        //(overwrite)
        try (BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(f, false), StandardCharsets.UTF_8))) {
            for (String outLine : keep) {
                writer.write(outLine);
                writer.newLine();
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(parentFrame, "Error writing messages file: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        return removed;
    }

    private void displayReport() {
        StringBuilder sb = new StringBuilder();
        sb.append("Full Report of Sent Messages:\n\n");
        if (sentMessages.isEmpty()) {
            sb.append("No sent messages.\n");
        } else {
            for (Message m : sentMessages) {
                sb.append("Hash: ").append(m.getMessageHash()).append("\n");
                sb.append("ID: ").append(m.getMessageId()).append("\n");
                sb.append("Number: ").append(m.getMessageNumber()).append("\n");
                sb.append("Recipient: ").append(m.getRecipient()).append("\n");
                sb.append("Message: ").append(m.getContent()).append("\n");
                sb.append("Status: ").append(m.getStatus()).append("\n");
                sb.append("----\n");
            }
        }
        JOptionPane.showMessageDialog(parentFrame, sb.toString(), "Report", JOptionPane.INFORMATION_MESSAGE);
    }

    
      //Loads stored messages from the messages.json file 
     // Extracts keys messageId, messageNumber, recipient, message, hash, status.
     
    private void loadStoredMessagesFromFile() {
        File f = new File(MESSAGES_FILE);
        if (!f.exists()) {
            JOptionPane.showMessageDialog(parentFrame, "No messages file found (" + MESSAGES_FILE + ")", "Load", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(f))) {
            String line;
            int loaded = 0;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;

                String msgId = extractJsonStringValue(line, "messageId");
                String msgNumStr = extractJsonStringValue(line, "messageNumber");
                int msgNum = -1;
                try { msgNum = Integer.parseInt(msgNumStr); } catch (Exception ex) { msgNum = -1; }

                String recipient = extractJsonStringValue(line, "recipient");
                String message = extractJsonStringValue(line, "message");
                String hash = extractJsonStringValue(line, "hash");
                String status = extractJsonStringValue(line, "status");

                Message m;
                if (msgId != null && msgNum != -1) {
                    m = new Message(msgId, msgNum, recipient, message, hash, status);
                } else {
                    m = new Message(recipient, message);
                    m.setStatus(status != null ? status : "stored");
                }
                // store in storedMessages if status == stored, otherwise in sent/discarded accordingly
                if ("sent".equalsIgnoreCase(m.getStatus())) {
                    sentMessages.add(m);
                } else if ("discarded".equalsIgnoreCase(m.getStatus())) {
                    discardedMessages.add(m);
                } else {
                    storedMessages.add(m);
                }
                loaded++;
            }
            JOptionPane.showMessageDialog(parentFrame, "Loaded " + loaded + " messages from file.", "Loaded", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(parentFrame, "Error loading stored messages: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    
    private String extractJsonStringValue(String json, String key) {
        try {
            int idx = json.indexOf("\"" + key + "\"");
            if (idx == -1) return null;
            int colon = json.indexOf(":", idx);
            if (colon == -1) return null;
            int start = colon + 1;
            while (start < json.length() && Character.isWhitespace(json.charAt(start))) start++;
            if (start >= json.length()) return null;
            char c = json.charAt(start);
            if (c == '"') {
                int s = start + 1;
                StringBuilder sb = new StringBuilder();
                boolean escape = false;
                for (int i = s; i < json.length(); i++) {
                    char ch = json.charAt(i);
                    if (escape) {
                        switch (ch) {
                            case '"': sb.append('"'); break;
                            case '\\': sb.append('\\'); break;
                            case 'b': sb.append('\b'); break;
                            case 'f': sb.append('\f'); break;
                            case 'n': sb.append('\n'); break;
                            case 'r': sb.append('\r'); break;
                            case 't': sb.append('\t'); break;
                            case 'u':
                                if (i + 4 < json.length()) {
                                    String hex = json.substring(i+1, i+5);
                                    try {
                                        int code = Integer.parseInt(hex, 16);
                                        sb.append((char) code);
                                        i += 4;
                                    } catch (Exception ex) {
                                        
                                        sb.append("\\u").append(hex);
                                        i += 4;
                                    }
                                } else {
                                    sb.append("\\u");
                                }
                                break;
                            default:
                                sb.append(ch);
                        }
                        escape = false;
                    } else {
                        if (ch == '\\') {
                            escape = true;
                        } else if (ch == '"') {
                            return sb.toString();
                        } else {
                            sb.append(ch);
                        }
                    }
                }
                return sb.toString();
            } else {
                int end = start;
                while (end < json.length() && json.charAt(end) != ',' && json.charAt(end) != '}') end++;
                return json.substring(start, end).trim();
            }
        } catch (Exception ex) {
            return null;
        }
    }

    private void saveMessageToFile(JSONObject json) {
        try (BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(new File(MESSAGES_FILE), true), StandardCharsets.UTF_8))) {
            writer.write(json.toString());
            writer.newLine();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(parentFrame, "Error saving message: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
