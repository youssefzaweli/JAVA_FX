# Community Module Implementation

## Overview
This document describes the complete Community module implementation for the MindForge JavaFX application.

## Database Setup

### Connection Details
- **Database Type**: MariaDB
- **Host**: localhost
- **Port**: 3306
- **Database Name**: mindforge_db
- **Username**: root
- **Password**: (empty)
- **JDBC URL**: `jdbc:mariadb://localhost:3306/mindforge_db`

### Required Tables
The application expects the following tables to exist in the database:

1. **users** - User accounts with role field
2. **virtual_rooms** - Chat rooms
3. **chat_messages** - Messages in virtual rooms
4. **shared_task** - Challenges shared between users
5. **claims** - Support tickets

## Architecture

### Layered Structure
```
src/main/java/com/example/
├── entity/              # JPA entities
│   ├── User.java
│   ├── VirtualRoom.java
│   ├── ChatMessage.java
│   ├── SharedTask.java
│   └── Claim.java
├── service/             # Business logic layer
│   ├── GenericService.java
│   ├── GenericServiceImpl.java
│   ├── UserService.java
│   ├── UserSession.java (singleton for auth)
│   ├── VirtualRoomService.java
│   ├── ChatMessageService.java
│   ├── SharedTaskService.java
│   └── ClaimService.java
├── controllers/         # JavaFX controllers
│   ├── MainController.java
│   ├── LoginController.java
│   ├── CommunityHubController.java
│   ├── ChatMessageController.java
│   ├── SharedTaskController.java
│   ├── ClaimController.java
│   └── ValidationUtils.java
└── MainApplication.java # Entry point

src/main/resources/
├── views/               # FXML views
│   ├── LoginView.fxml
│   ├── MainView.fxml
│   ├── CommunityHubView.fxml
│   ├── ChatMessageView.fxml
│   ├── SharedTaskView.fxml
│   └── ClaimView.fxml
├── styles/
│   └── main.css
└── META-INF/
    └── persistence.xml
```

## Features Implemented

### A) Community Hub
Central dashboard with navigation to:
- Send Challenge
- Received Challenges (Inbox)
- Sent Challenges (Outbox)
- Create Support Ticket
- My Tickets
- Manage All Tickets (Admin only)
- Virtual Rooms & Chat

### B) Chat Messages in Virtual Rooms
**Features:**
- Send message
- Edit message (author or admin only)
- Delete message (author or admin only)
- List messages by room
- Show edited state and timestamps

**Validation:**
- Content required
- Max length enforced

### C) Shared Challenges (SharedTask)
**Features:**
- Send challenge to another user
- File attachment support (max 10 MB)
- Inbox view (received challenges)
- Outbox view (sent challenges)
- Respond with Accept/Reject (recipient only)
- Filter by status and category
- Status badges (PENDING, ACCEPTED, REJECTED, COMPLETED)
- Difficulty badges (EASY, MEDIUM, HARD)
- Category badges (TECH_SKILLS, SOFT_SKILLS, PHYSICAL, CREATIVE)

**Validation:**
- Title required (3-150 chars)
- Category required
- Recipient required
- Cannot send to yourself
- File size validation

**Permissions:**
- Only recipient can respond
- Only sender or admin can delete
- Updates respondedAt when answered

### D) Support Tickets (Claim)
**User Features:**
- Create ticket
- View my tickets (sorted newest first)
- View ticket details

**Admin Features:**
- View all tickets
- Update status, priority, admin notes
- Assign/unassign tickets
- Dynamic search (title, description, creator)
- Combined filters (status, priority, assignee)
- Statistics dashboard:
  - Total tickets
  - Open count
  - In Progress count
  - Resolved count
  - Closed count
- Sort by date, priority, status

**Validation:**
- Title required (3-150 chars)
- Description required (10-2000 chars)
- Status required (OPEN, IN_PROGRESS, RESOLVED, CLOSED)
- Priority required (LOW, MEDIUM, HIGH, CRITICAL)
- Admin notes max 1000 chars

**Permissions:**
- Only ticket owner or admin can view
- Only admin can update/delete
- Auto-set resolvedAt when status becomes RESOLVED/CLOSED

**UI Features:**
- Color-coded status badges
- Color-coded priority badges
- Real-time search
- Filter bar (admin only)
- Statistics bar (admin only)

## Security & Authorization

### UserSession Singleton
- Stores currently authenticated user
- Provides `isAdmin()` check
- Used throughout controllers for permission checks

### Role-Based Access Control
- **ROLE_USER**: Standard user permissions
- **ROLE_ADMIN**: Full access to all features

### Permission Enforcement
- UI elements hidden/disabled based on role
- Business logic validates permissions
- Database operations check user context

## Navigation Flow

```
LoginView
    ↓
MainView (Main Menu)
    ↓
CommunityHubView (Community Dashboard)
    ├→ SharedTaskView (Send/Inbox/Outbox modes)
    ├→ ClaimView (Create/MyTickets/Admin modes)
    └→ ChatMessageView (Virtual Rooms)
```

## Controller Modes

### SharedTaskController
- **SEND**: Create and send new challenges
- **INBOX**: View received challenges, respond with Accept/Reject
- **OUTBOX**: View sent challenges, delete own challenges

### ClaimController
- **CREATE**: Create new support ticket
- **MY_TICKETS**: View user's own tickets
- **ADMIN**: Full ticket management with search, filters, stats

## Running the Application

### Prerequisites
1. Java 17 or higher
2. Maven 3.6+
3. MariaDB server running on localhost:3306
4. Database `mindforge_db` created with required tables

### Build & Run
```bash
# Compile
mvn clean compile

# Run
mvn javafx:run

# Or package and run
mvn clean package
java -jar target/java10-1.0-SNAPSHOT.jar
```

### First Login
1. Application starts with LoginView
2. Enter username from database
3. Enter password (plain text match for demo)
4. System loads user and sets UserSession
5. Navigate to Community Hub

## Validation Rules

### SharedTask (Challenge)
- Title: 3-150 characters, required
- Description: optional
- Category: required enum
- Difficulty: optional enum
- Recipient: required, cannot be self
- Attachment: max 10 MB

### Claim (Support Ticket)
- Title: 3-150 characters, required
- Description: 10-2000 characters, required
- Status: required enum
- Priority: required enum
- Admin Notes: max 1000 characters

### ChatMessage
- Content: required, max length enforced
- Sender: required
- Virtual Room: required

## Code Quality Features

### Transaction Safety
- All database operations wrapped in transactions
- Automatic rollback on error
- EntityManager properly closed in finally blocks

### Error Handling
- Try-catch blocks in all CRUD operations
- User-friendly error messages via Alert dialogs
- Success confirmations for all operations

### Input Validation
- Centralized ValidationUtils class
- Client-side validation before database operations
- Length constraints enforced
- Required field checks
- Business rule validation (e.g., can't send challenge to self)

## Styling

### Color Scheme
- Primary: #007BFF (blue)
- Success: #28a745 (green)
- Danger: #dc3545 (red)
- Warning: #fd7e14 (orange)
- Info: #17a2b8 (cyan)
- Secondary: #6c757d (gray)
- Community: #6f42c1 (purple)

### UI Patterns
- Consistent button styling with hover effects
- Color-coded status and priority badges
- Clean card-based layouts
- Responsive form sections
- Table-based data display with selection

## Testing Checklist

### Authentication
- [ ] Login with valid credentials
- [ ] Login with invalid credentials
- [ ] Admin role detection
- [ ] User role detection

### Community Hub
- [ ] All buttons visible
- [ ] Admin button hidden for non-admins
- [ ] Navigation to all sub-views works

### Challenges (SharedTask)
- [ ] Send challenge
- [ ] View inbox
- [ ] View outbox
- [ ] Accept challenge
- [ ] Reject challenge
- [ ] Filter by status
- [ ] Filter by category
- [ ] File attachment
- [ ] Delete own challenge

### Support Tickets (Claim)
- [ ] Create ticket
- [ ] View my tickets
- [ ] Admin: view all tickets
- [ ] Admin: search tickets
- [ ] Admin: filter tickets
- [ ] Admin: update ticket
- [ ] Admin: assign ticket
- [ ] Admin: view statistics
- [ ] Status color coding
- [ ] Priority color coding

### Chat Messages
- [ ] Send message
- [ ] Edit message
- [ ] Delete message
- [ ] View by room
- [ ] Permission checks

## Known Limitations

1. **Authentication**: Uses plain-text password comparison (demo only)
2. **File Storage**: Attachments stored as file paths, not in database
3. **Pagination**: Not implemented for large datasets
4. **Export**: CSV/PDF export not implemented
5. **Charts**: Statistics shown as text, no visual charts

## Future Enhancements

1. Implement proper password hashing (BCrypt)
2. Add pagination for large result sets
3. Implement CSV/PDF export for tickets
4. Add JavaFX charts for statistics visualization
5. Implement real-time chat updates
6. Add email notifications (if required)
7. Add file upload to server/database
8. Implement audit logging
9. Add user profile management
10. Implement room participant management

## Troubleshooting

### Database Connection Issues
- Verify MariaDB is running
- Check database name is `mindforge_db`
- Verify user `root` has access
- Check port 3306 is not blocked

### Compilation Errors
- Ensure Java 17 is installed
- Verify Maven dependencies downloaded
- Check JAVA_HOME environment variable
- Run `mvn clean install` to refresh

### Runtime Errors
- Check persistence.xml configuration
- Verify all entities are registered
- Check database tables exist
- Verify foreign key relationships

### UI Issues
- Verify FXML files are in resources/views/
- Check CSS file is in resources/styles/
- Verify fx:controller paths match package structure
- Check fx:id matches @FXML field names

## Contact & Support

For issues or questions about the Community module implementation, refer to the codebase documentation or contact the development team.
