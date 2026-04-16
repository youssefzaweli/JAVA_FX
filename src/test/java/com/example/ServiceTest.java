package com.example;

import com.example.entity.*;
import com.example.service.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import java.util.Optional;

public class ServiceTest {
    
    private UserService userService;
    private VirtualRoomService roomService;
    private ChatMessageService messageService;
    private ClaimService claimService;
    private SharedTaskService taskService;
    
    private User testUser;
    private VirtualRoom testRoom;
    
    @BeforeEach
    public void setUp() {
        userService = new UserService();
        roomService = new VirtualRoomService();
        messageService = new ChatMessageService();
        claimService = new ClaimService();
        taskService = new SharedTaskService();
        
        // Create test data
        testUser = new User("testuser", "test@example.com", "password", "Test", "User");
        testRoom = new VirtualRoom("Test Room", "A test room", "general");
        
        // Save test data
        testUser = userService.save(testUser);
        testRoom = roomService.save(testRoom);
    }
    
    @AfterEach
    public void tearDown() {
        // Clean up test data
        try {
            // Delete in correct order to avoid foreign key constraints
            List<SharedTask> tasks = taskService.findAll();
            for (SharedTask task : tasks) {
                taskService.deleteById(task.getId());
            }
            
            List<Claim> claims = claimService.findAll();
            for (Claim claim : claims) {
                claimService.deleteById(claim.getId());
            }
            
            List<ChatMessage> messages = messageService.findAll();
            for (ChatMessage message : messages) {
                messageService.deleteById(message.getId());
            }
            
            List<VirtualRoom> rooms = roomService.findAll();
            for (VirtualRoom room : rooms) {
                roomService.deleteById(room.getId());
            }
            
            List<User> users = userService.findAll();
            for (User user : users) {
                userService.deleteById(user.getId());
            }
        } catch (Exception e) {
            System.err.println("Error during cleanup: " + e.getMessage());
        }
        
        // Close services
        userService.close();
        roomService.close();
        messageService.close();
        claimService.close();
        taskService.close();
    }
    
    @Test
    public void testUserService() {
        // Test create
        User newUser = new User("newuser", "new@example.com", "password", "New", "User");
        User savedUser = userService.save(newUser);
        assertNotNull(savedUser.getId());
        assertEquals("newuser", savedUser.getUsername());
        
        // Test read
        Optional<User> foundUser = userService.findById(savedUser.getId());
        assertTrue(foundUser.isPresent());
        assertEquals(savedUser.getUsername(), foundUser.get().getUsername());
        
        // Test find by username
        Optional<User> userByUsername = userService.findByUsername("newuser");
        assertTrue(userByUsername.isPresent());
        assertEquals("newuser", userByUsername.get().getUsername());
        
        // Test update
        savedUser.setFirstName("Updated");
        User updatedUser = userService.update(savedUser);
        assertEquals("Updated", updatedUser.getFirstName());
        
        // Test delete
        userService.deleteById(savedUser.getId());
        assertFalse(userService.existsById(savedUser.getId()));
    }
    
    @Test
    public void testVirtualRoomService() {
        // Test create
        VirtualRoom newRoom = new VirtualRoom("New Room", "A new room", "chat");
        VirtualRoom savedRoom = roomService.save(newRoom);
        assertNotNull(savedRoom.getId());
        assertEquals("New Room", savedRoom.getName());
        
        // Test find by name
        Optional<VirtualRoom> foundRoom = roomService.findByName("New Room");
        assertTrue(foundRoom.isPresent());
        assertEquals("New Room", foundRoom.get().getName());
        
        // Test find active rooms
        List<VirtualRoom> activeRooms = roomService.findActiveRooms();
        assertTrue(activeRooms.size() >= 1);
        
        // Test toggle status
        VirtualRoom toggledRoom = roomService.toggleRoomStatus(savedRoom.getId());
        assertFalse(toggledRoom.isActive());
    }
    
    @Test
    public void testChatMessageService() {
        // Test create
        ChatMessage message = new ChatMessage("Test message", testUser, testRoom);
        ChatMessage savedMessage = messageService.save(message);
        assertNotNull(savedMessage.getId());
        assertEquals("Test message", savedMessage.getContent());
        
        // Test find by sender
        List<ChatMessage> senderMessages = messageService.findBySender(testUser);
        assertTrue(senderMessages.size() >= 1);
        
        // Test find by room
        List<ChatMessage> roomMessages = messageService.findByVirtualRoom(testRoom);
        assertTrue(roomMessages.size() >= 1);
        
        // Test edit message
        ChatMessage editedMessage = messageService.editMessage(savedMessage.getId(), "Edited message");
        assertEquals("Edited message", editedMessage.getContent());
        assertTrue(editedMessage.isEdited());
        assertNotNull(editedMessage.getEditedAt());
        
        // Test find edited messages
        List<ChatMessage> editedMessages = messageService.findEditedMessages();
        assertTrue(editedMessages.size() >= 1);
    }
    
    @Test
    public void testClaimService() {
        // Test create
        Claim claim = new Claim("Test Claim", "Test description", Claim.ClaimPriority.MEDIUM, testUser);
        Claim savedClaim = claimService.save(claim);
        assertNotNull(savedClaim.getId());
        assertEquals("Test Claim", savedClaim.getTitle());
        
        // Test find by status
        List<Claim> openClaims = claimService.findByStatus(Claim.ClaimStatus.OPEN);
        assertTrue(openClaims.size() >= 1);
        
        // Test find by priority
        List<Claim> mediumClaims = claimService.findByPriority(Claim.ClaimPriority.MEDIUM);
        assertTrue(mediumClaims.size() >= 1);
        
        // Test find by created by
        List<Claim> userClaims = claimService.findByCreatedBy(testUser);
        assertTrue(userClaims.size() >= 1);
        
        // Test update status
        Claim updatedClaim = claimService.updateClaimStatus(savedClaim.getId(), Claim.ClaimStatus.IN_PROGRESS, "Working on it");
        assertEquals(Claim.ClaimStatus.IN_PROGRESS, updatedClaim.getStatus());
        assertEquals("Working on it", updatedClaim.getAdminNotes());
        
        // Test assign claim
        User assignee = new User("assignee", "assignee@example.com", "password", "Assignee", "User");
        assignee = userService.save(assignee);
        
        Claim assignedClaim = claimService.assignClaim(savedClaim.getId(), assignee);
        assertEquals(assignee, assignedClaim.getAssignedTo());
    }
    
    @Test
    public void testSharedTaskService() {
        // Test create
        User recipient = new User("recipient", "recipient@example.com", "password", "Recipient", "User");
        recipient = userService.save(recipient);
        
        SharedTask task = new SharedTask("Test Task", "Test description", SharedTask.TaskCategory.SOFT_SKILLS, testUser, recipient);
        SharedTask savedTask = taskService.save(task);
        assertNotNull(savedTask.getId());
        assertEquals("Test Task", savedTask.getTitle());
        
        // Test find by status
        List<SharedTask> pendingTasks = taskService.findByStatus(SharedTask.TaskStatus.PENDING);
        assertTrue(pendingTasks.size() >= 1);
        
        // Test find by category
        List<SharedTask> softSkillsTasks = taskService.findByCategory(SharedTask.TaskCategory.SOFT_SKILLS);
        assertTrue(softSkillsTasks.size() >= 1);
        
        // Test find by shared by
        List<SharedTask> sharedByUser = taskService.findBySharedBy(testUser);
        assertTrue(sharedByUser.size() >= 1);
        
        // Test find tasks between users
        List<SharedTask> tasksBetween = taskService.findTasksBetweenUsers(testUser, recipient);
        assertTrue(tasksBetween.size() >= 1);
        
        // Test update status
        SharedTask updatedTask = taskService.updateTaskStatus(savedTask.getId(), SharedTask.TaskStatus.ACCEPTED);
        assertEquals(SharedTask.TaskStatus.ACCEPTED, updatedTask.getStatus());
        assertNotNull(updatedTask.getRespondedAt());
        
        // Test update attachment
        SharedTask taskWithAttachment = taskService.updateTaskAttachment(savedTask.getId(), "/path/to/attachment.pdf");
        assertEquals("/path/to/attachment.pdf", taskWithAttachment.getAttachment());
    }
    
    @Test
    public void testGenericServiceOperations() {
        // Test findAll
        List<User> users = userService.findAll();
        assertTrue(users.size() >= 1);
        
        // Test existsById
        assertTrue(userService.existsById(testUser.getId()));
        assertFalse(userService.existsById(99999));
        
        // Test update non-existent entity
        User nonExistentUser = new User();
        nonExistentUser.setId(99999);
        assertThrows(Exception.class, () -> userService.update(nonExistentUser));
    }
    
    @Test
    public void testValidationConstraints() {
        // Test null username
        User invalidUser = new User();
        invalidUser.setUsername(null);
        assertThrows(Exception.class, () -> userService.save(invalidUser));
        
        // Test empty title for claim
        Claim invalidClaim = new Claim();
        invalidClaim.setTitle("");
        invalidClaim.setCreatedBy(testUser);
        assertThrows(Exception.class, () -> claimService.save(invalidClaim));
        
        // Test null content for message
        ChatMessage invalidMessage = new ChatMessage();
        invalidMessage.setContent(null);
        invalidMessage.setSender(testUser);
        invalidMessage.setVirtualRoom(testRoom);
        assertThrows(Exception.class, () -> messageService.save(invalidMessage));
    }
}
