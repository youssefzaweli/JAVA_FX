# MindForge Community Module - Setup & Testing Guide

## Quick Start

### 1. Database Setup
```bash
# Start MariaDB/MySQL server
# Run the database setup script
mysql -u root -p < database_setup.sql
```

### 2. Build & Run
```bash
# Compile the project
mvn clean compile

# Run the application
mvn javafx:run
```

### 3. Login
- **Admin User**: username: `admin`, password: `admin123`
- **Regular Users**: `alice/alice123`, `bob/bob123`, `charlie/charlie123`

## Testing Checklist

### Authentication & Navigation
- [ ] Login with admin credentials
- [ ] Login with regular user credentials
- [ ] Navigate to Community Hub from main menu
- [ ] Verify admin-only buttons are hidden for regular users

### Community Hub
- [ ] All navigation buttons work
- [ ] Admin tickets button only visible to admin
- [ ] Welcome message shows current user and role

### Chat Messages & Virtual Rooms
- [ ] Select a virtual room
- [ ] Join a room (if not already participant)
- [ ] Send a message
- [ ] Edit your own message
- [ ] Try to edit someone else's message (should fail)
- [ ] Delete your own message
- [ ] Try to delete someone else's message (should fail)
- [ ] Leave a room
- [ ] Verify edited messages show "✓ Edited" indicator

### Shared Challenges
#### Send Challenge
- [ ] Create new challenge with all fields
- [ ] Add file attachment (test file size validation)
- [ ] Send to another user
- [ ] Verify cannot send to yourself

#### Inbox (Received Challenges)
- [ ] View received challenges
- [ ] Accept a challenge
- [ ] Reject a challenge
- [ ] Filter by status
- [ ] Filter by category

#### Outbox (Sent Challenges)
- [ ] View sent challenges
- [ ] Delete your own challenge
- [ ] Filter by status and category

### Support Tickets
#### Create Ticket
- [ ] Create new ticket with required fields
- [ ] Verify validation (title length, description length)
- [ ] Submit ticket

#### My Tickets
- [ ] View your own tickets
- [ ] Verify sorted by newest first
- [ ] Cannot see other users' tickets

#### Admin Ticket Management
- [ ] Login as admin
- [ ] View all tickets
- [ ] Search tickets by keyword
- [ ] Filter by status, priority, assignee
- [ ] Update ticket status and priority
- [ ] Assign ticket to user
- [ ] Add admin notes
- [ ] View statistics (total, open, in-progress, resolved, closed)
- [ ] Verify color coding for status and priority

### Permission Testing
#### Regular User Limitations
- [ ] Cannot access admin ticket management
- [ ] Cannot edit other users' messages
- [ ] Cannot delete other users' messages
- [ ] Cannot respond to challenges not sent to them
- [ ] Cannot see tickets created by other users

#### Admin Privileges
- [ ] Can access all ticket management features
- [ ] Can edit any message
- [ ] Can delete any message
- [ ] Can view all tickets
- [ ] Can manage ticket assignments

### Data Validation
- [ ] Empty message content rejected
- [ ] Message content over 1000 chars rejected
- [ ] Empty ticket title rejected
- [ ] Ticket title under 3 chars rejected
- [ ] Ticket title over 150 chars rejected
- [ ] Empty ticket description rejected
- [ ] Ticket description under 10 chars rejected
- [ ] Ticket description over 2000 chars rejected
- [ ] Challenge title validation (3-150 chars)
- [ ] File attachment size validation (max 10MB)

### UI/UX Features
- [ ] Status badges color-coded correctly
- [ ] Priority badges color-coded correctly
- [ ] Difficulty badges color-coded correctly
- [ ] Edited message indicators work
- [ ] Form validation messages clear
- [ ] Success/error alerts appropriate
- [ ] Navigation breadcrumbs work
- [ ] Tables sortable and selectable

## Sample Test Scenarios

### Scenario 1: Complete Challenge Flow
1. Login as `alice`
2. Go to Community Hub → Send Challenge
3. Create challenge for `bob` with attachment
4. Logout and login as `bob`
5. Go to Community Hub → Received Challenges
6. Accept the challenge from `alice`
7. Verify status updated and respondedAt set

### Scenario 2: Support Ticket Lifecycle
1. Login as `charlie`
2. Go to Community Hub → Create Support Ticket
3. Create high-priority ticket
4. Logout and login as `admin`
5. Go to Community Hub → Manage All Tickets (Admin)
6. Find Charlie's ticket using search
7. Assign to yourself
8. Update status to IN_PROGRESS
9. Add admin notes
10. Update status to RESOLVED
11. Verify statistics updated

### Scenario 3: Chat Room Interaction
1. Login as `alice`
2. Go to Community Hub → Virtual Rooms & Chat
3. Select "Tech Talk" room
4. Join room if not already participant
5. Send several messages
6. Edit one of your messages
7. Login as `bob` (different browser/session)
8. Join same room
9. Send message
10. Try to edit Alice's message (should fail)
11. Login as `admin`
12. Edit any message (should work)

## Troubleshooting

### Common Issues

#### Database Connection
- Verify MariaDB is running on port 3306
- Check database `mindforge_db` exists
- Verify user `root` has access with empty password

#### Compilation Errors
- Ensure Java 17+ is installed
- Run `mvn clean install` to refresh dependencies
- Check JAVA_HOME environment variable

#### Runtime Errors
- Check console for JPA/Hibernate errors
- Verify all entities are registered in persistence.xml
- Check foreign key constraints in database

#### UI Issues
- Verify FXML files are in correct locations
- Check fx:controller paths match package structure
- Ensure CSS file is loaded properly

### Performance Notes
- Large datasets may need pagination (not implemented)
- File attachments stored as paths, not in database
- No real-time chat updates (manual refresh needed)

## Architecture Overview

### Package Structure
```
com.example/
├── entity/           # JPA entities
├── service/          # Business logic
├── controllers/      # JavaFX controllers
├── util/            # Utilities
└── MainApplication  # Entry point
```

### Key Design Patterns
- **Repository Pattern**: GenericService/GenericServiceImpl
- **Singleton**: UserSession for authentication
- **MVC**: Controllers handle UI, Services handle business logic
- **Strategy Pattern**: Controller modes (CREATE/MY_TICKETS/ADMIN)

### Security Features
- Role-based access control
- Permission checks in business layer
- Input validation and sanitization
- Transaction-safe database operations

## Future Enhancements

### Immediate Improvements
1. Add pagination for large datasets
2. Implement real-time chat updates
3. Add file upload to server/database
4. Implement proper password hashing

### Advanced Features
1. Add JavaFX charts for statistics
2. Implement CSV/PDF export
3. Add email notifications
4. Implement audit logging
5. Add user profile management
6. Real-time notifications

## Support

For issues or questions:
1. Check console logs for error details
2. Verify database schema matches expectations
3. Test with sample data provided
4. Review permission settings for user roles

The Community module is now fully functional with all required features implemented according to the specifications.