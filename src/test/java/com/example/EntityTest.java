package com.example;

import com.example.entity.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDateTime;

public class EntityTest {
    
    private User user;
    private VirtualRoom virtualRoom;
    private ChatMessage chatMessage;
    private Claim claim;
    private SharedTask sharedTask;
    
    @BeforeEach
    public void setUp() {
        user = new User("testuser", "test@example.com", "password", "Test", "User");
        virtualRoom = new VirtualRoom("Test Room", "A test room", "general");
        chatMessage = new ChatMessage("Test message", user, virtualRoom);
        claim = new Claim("Test Claim", "Test description", Claim.ClaimPriority.HIGH, user);
        sharedTask = new SharedTask("Test Task", "Test task description", SharedTask.TaskCategory.TECH_SKILLS, user, user);
    }
    
    @Test
    public void testUserCreation() {
        assertEquals("testuser", user.getUsername());
        assertEquals("test@example.com", user.getEmail());
        assertEquals("Test", user.getFirstName());
        assertEquals("User", user.getLastName());
        assertNotNull(user.getCreatedAt());
    }
    
    @Test
    public void testVirtualRoomCreation() {
        assertEquals("Test Room", virtualRoom.getName());
        assertEquals("A test room", virtualRoom.getDescription());
        assertEquals("general", virtualRoom.getRoomType());
        assertTrue(virtualRoom.isActive());
        assertNotNull(virtualRoom.getCreatedAt());
    }
    
    @Test
    public void testChatMessageCreation() {
        assertEquals("Test message", chatMessage.getContent());
        assertEquals(user, chatMessage.getSender());
        assertEquals(virtualRoom, chatMessage.getVirtualRoom());
        assertFalse(chatMessage.isEdited());
        assertNotNull(chatMessage.getCreatedAt());
    }
    
    @Test
    public void testClaimCreation() {
        assertEquals("Test Claim", claim.getTitle());
        assertEquals("Test description", claim.getDescription());
        assertEquals(Claim.ClaimPriority.HIGH, claim.getPriority());
        assertEquals(Claim.ClaimStatus.OPEN, claim.getStatus());
        assertEquals(user, claim.getCreatedBy());
        assertNull(claim.getAssignedTo());
        assertNotNull(claim.getCreatedAt());
    }
    
    @Test
    public void testClaimStatusUpdate() {
        claim.setStatus(Claim.ClaimStatus.IN_PROGRESS);
        assertEquals(Claim.ClaimStatus.IN_PROGRESS, claim.getStatus());
        assertNotNull(claim.getUpdatedAt());
        
        claim.setStatus(Claim.ClaimStatus.RESOLVED);
        assertEquals(Claim.ClaimStatus.RESOLVED, claim.getStatus());
        assertNotNull(claim.getResolvedAt());
    }
    
    @Test
    public void testSharedTaskCreation() {
        assertEquals("Test Task", sharedTask.getTitle());
        assertEquals("Test task description", sharedTask.getDescription());
        assertEquals(SharedTask.TaskCategory.TECH_SKILLS, sharedTask.getCategory());
        assertEquals(SharedTask.TaskStatus.PENDING, sharedTask.getStatus());
        assertEquals(user, sharedTask.getSharedBy());
        assertEquals(user, sharedTask.getSharedWith());
        assertNotNull(sharedTask.getCreatedAt());
    }
    
    @Test
    public void testSharedTaskStatusUpdate() {
        sharedTask.setStatus(SharedTask.TaskStatus.ACCEPTED);
        assertEquals(SharedTask.TaskStatus.ACCEPTED, sharedTask.getStatus());
        assertNotNull(sharedTask.getRespondedAt());
        assertNotNull(sharedTask.getUpdatedAt());
    }
    
    @Test
    public void testChatMessageEdit() {
        LocalDateTime originalCreatedAt = chatMessage.getCreatedAt();
        chatMessage.setContent("Updated message");
        chatMessage.setEdited(true);
        chatMessage.setEditedAt(LocalDateTime.now());
        
        assertEquals("Updated message", chatMessage.getContent());
        assertTrue(chatMessage.isEdited());
        assertNotNull(chatMessage.getEditedAt());
        assertEquals(originalCreatedAt, chatMessage.getCreatedAt());
    }
    
    @Test
    public void testClaimAssignment() {
        User assignedUser = new User("assigneduser", "assigned@example.com", "password", "Assigned", "User");
        claim.setAssignedTo(assignedUser);
        
        assertEquals(assignedUser, claim.getAssignedTo());
        assertNotNull(claim.getUpdatedAt());
    }
    
    @Test
    public void testSharedTaskDifficulty() {
        assertNull(sharedTask.getDifficulty());
        
        sharedTask.setDifficulty(SharedTask.TaskDifficulty.MEDIUM);
        assertEquals(SharedTask.TaskDifficulty.MEDIUM, sharedTask.getDifficulty());
        assertNotNull(sharedTask.getUpdatedAt());
    }
    
    @Test
    public void testVirtualRoomToggle() {
        assertTrue(virtualRoom.isActive());
        
        virtualRoom.setActive(false);
        assertFalse(virtualRoom.isActive());
    }
    
    @Test
    public void testEntityToString() {
        String userString = user.toString();
        assertTrue(userString.contains("testuser"));
        assertTrue(userString.contains("test@example.com"));
        
        String claimString = claim.toString();
        assertTrue(claimString.contains("Test Claim"));
        assertTrue(claimString.contains("HIGH"));
    }
}
