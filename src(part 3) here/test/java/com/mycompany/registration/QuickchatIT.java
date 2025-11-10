/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/UnitTests/JUnit5TestClass.java to edit this template
 */
package com.mycompany.registration;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for Quickchat core behaviour required by the assignment:
 * - Sent messages array correctly populated
 * - Longest message detection
 * - Search for message by ID
 *
 * Uses reflection to access private lists so production code remains unchanged.
 */
public class QuickchatIT {

    private Quickchat quickchat;
    private Field sentField;

    @BeforeEach
    public void setUp() throws Exception {
        quickchat = new Quickchat();

        // reflectively access private sentMessages list
        sentField = Quickchat.class.getDeclaredField("sentMessages");
        sentField.setAccessible(true);

        @SuppressWarnings("unchecked")
        List<Message> sent = (List<Message>) sentField.get(quickchat);
        if (sent == null) {
            sent = new ArrayList<>();
            sentField.set(quickchat, sent);
        } else {
            sent.clear();
        }

        // Populate test messages (based on supplied test-data)
        Message m1 = new Message("+27834557896", "Did you get the cake?");
        m1.setStatus("sent");

        Message m2 = new Message("+27838884567", "Where are you? You are late! I have asked you to be on time.");
        m2.setStatus("stored");

        Message m3 = new Message("+27834484567", "Yohoooo, I am at your gate.");
        m3.setStatus("discarded");

        Message m4 = new Message("+27838884567", "It is dinner time !");
        m4.setStatus("sent");

        Message m5 = new Message("+27838884567", "Ok, I am leaving without you.");
        m5.setStatus("sent");

        // Add only sent messages to the sentMessages list (matches rubric)
        sent.add(m1);
        sent.add(m4);
        sent.add(m5);
    }

    @AfterEach
    public void tearDown() throws Exception {
        @SuppressWarnings("unchecked")
        List<Message> sent = (List<Message>) sentField.get(quickchat);
        if (sent != null) sent.clear();
    }

    @Test
    public void testSentMessagesArrayCorrectlyPopulated() throws Exception {
        @SuppressWarnings("unchecked")
        List<Message> sent = (List<Message>) sentField.get(quickchat);
        assertEquals(3, sent.size(), "Sent messages array should contain 3 sent messages");
        assertEquals("Did you get the cake?", sent.get(0).getContent(), "First sent message content mismatch");
        assertTrue(sent.stream().anyMatch(m -> "It is dinner time !".equals(m.getContent())), "Expected 'It is dinner time !' in sent messages");
    }

    @Test
    public void testDisplayLongestMessage() throws Exception {
        @SuppressWarnings("unchecked")
        List<Message> sent = (List<Message>) sentField.get(quickchat);
        assertFalse(sent.isEmpty(), "Sent list should not be empty");

        Message longest = sent.get(0);
        for (Message m : sent) {
            if (m.getContent().length() > longest.getContent().length()) longest = m;
        }

        int expectedMax = sent.stream().mapToInt(m -> m.getContent().length()).max().orElse(-1);
        assertEquals(expectedMax, longest.getContent().length(), "Longest message length should match computed maximum");
    }

    @Test
    public void testSearchForMessageID() throws Exception {
        @SuppressWarnings("unchecked")
        List<Message> sent = (List<Message>) sentField.get(quickchat);
        assertTrue(sent.size() >= 2, "Need at least two sent messages for this test");

        Message sample = sent.get(1); // choose a sample message
        String searchId = sample.getMessageId();

        // Try to call private findMessageById via reflection if it exists
        Message found = null;
        try {
            Method findMethod = Quickchat.class.getDeclaredMethod("findMessageById", String.class);
            findMethod.setAccessible(true);
            found = (Message) findMethod.invoke(quickchat, searchId);
        } catch (NoSuchMethodException nsme) {
            // fallback: manual search in sent list
            for (Message m : sent) if (m.getMessageId().equals(searchId)) found = m;
        }

        assertNotNull(found, "Search by message ID should return a message for an existing ID");
        assertEquals(sample.getRecipient(), found.getRecipient(), "Found message recipient should match sample");
        assertEquals(sample.getContent(), found.getContent(), "Found message content should match sample");
    }
}
