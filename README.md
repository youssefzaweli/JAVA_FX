# Entity Management System

A comprehensive JavaFX application for managing Chat Messages, Claims, and Shared Tasks with full CRUD operations, input validation, and professional UI design.

## Features

### Entities
- **ChatMessage**: Front-end entity for managing chat messages with sender and virtual room relationships
- **Claim**: Back/Front entity for managing claims with status, priority, and assignment tracking
- **SharedTask**: Front-end entity for managing shared tasks with file attachments and status tracking

### Core Functionality
- **CRUD Operations**: Create, Read, Update, Delete for all entities
- **Input Validation**: Comprehensive validation for all fields including email, username, dates, and required fields
- **Professional UI**: Modern JavaFX interface with professional styling and navigation
- **Database Integration**: JPA/Hibernate with MySQL database support
- **Unit Testing**: Comprehensive test coverage for entities, services, and validation

## Technical Stack

- **Java 17**
- **JavaFX 17.0.2**
- **JPA/Hibernate 5.6.15**
- **MySQL 8.0.33**
- **JUnit 5.9.2**
- **Maven**

## Project Structure

```
src/
|-- main/
|   |-- java/com/example/
|   |   |-- entity/          # JPA entities
|   |   |-- service/         # Business logic and data access
|   |   |-- controllers/     # JavaFX controllers
|   |   |-- MainApplication.java
|   |-- resources/
|   |   |-- views/           # FXML views
|   |   |-- styles/          # CSS styling
|   |   |-- persistence.xml  # JPA configuration
|-- test/
|   |-- java/com/example/    # Unit tests
```

## Database Setup

1. Install MySQL Server
2. Create a database named `java10_db`
3. Update database credentials in `src/main/resources/persistence.xml` if needed
4. The application will automatically create tables on first run

## Running the Application

### Using Maven
```bash
mvn clean compile
mvn javafx:run
```

### Using IDE
1. Import the project as a Maven project
2. Run the `MainApplication.java` class

## Usage

1. **Main Menu**: Choose between Chat Messages, Claims, or Shared Tasks
2. **Entity Management**: Each section provides full CRUD operations
3. **Navigation**: Use the "Back to Main" button to return to the main menu
4. **Validation**: All forms include real-time validation with error messages

## Entity Details

### ChatMessage
- **Fields**: content, sender (User), virtualRoom (VirtualRoom), isEdited, createdAt, editedAt
- **Operations**: Create messages, edit existing messages, view message history
- **Validation**: Content cannot be empty, sender and room must be selected

### Claim
- **Fields**: title, description, status (OPEN, IN_PROGRESS, RESOLVED, CLOSED), priority (LOW, MEDIUM, HIGH, CRITICAL), createdBy (User), assignedTo (User), adminNotes, timestamps
- **Operations**: Create claims, update status, assign to users, add admin notes
- **Validation**: Title (3-100 chars), description required, creator required

### SharedTask
- **Fields**: title, description, status (PENDING, ACCEPTED, REJECTED, COMPLETED), category (TECH_SKILLS, SOFT_SKILLS, PHYSICAL, CREATIVE), difficulty (EASY, MEDIUM, HARD), sharedBy (User), sharedWith (User), attachment
- **Operations**: Create tasks, update status, attach files, track responses
- **Validation**: Title (3-100 chars), status and category required, different users for sharing

## Testing

Run all tests:
```bash
mvn test
```

Run specific test classes:
```bash
mvn test -Dtest=EntityTest
mvn test -Dtest=ServiceTest
mvn test -Dtest=ValidationTest
```

## Configuration

### Database Configuration
Edit `src/main/resources/persistence.xml` to modify:
- Database URL
- Username/Password
- Hibernate settings

### Application Settings
- Main class: `com.example.MainApplication`
- CSS styling: `src/main/resources/styles/main.css`
- FXML views: `src/main/resources/views/`

## Dependencies

All dependencies are managed through Maven:
- JavaFX Controls, FXML, Graphics
- Hibernate Core & JPA API
- MySQL Connector
- JUnit 5 & TestFX
- Commons IO/FileUpload
- SLF4J Logging

## Features Implemented

### UI/UX
- Professional color scheme with modern design
- Responsive layout with proper spacing
- Hover effects and visual feedback
- Consistent styling across all components
- Error dialogs and success notifications

### Data Validation
- Email format validation
- Username format validation (3-20 chars, alphanumeric + underscore)
- Required field validation
- Date format validation (yyyy-MM-dd HH:mm:ss)
- String length validation
- Custom error messages

### Business Logic
- Automatic timestamp management
- Status change tracking
- Entity relationship management
- Transaction handling
- Error recovery

### Testing
- Entity creation and manipulation tests
- Service layer CRUD tests
- Validation utility tests
- Database integration tests
- Edge case and error condition tests

## Troubleshooting

### Common Issues
1. **Database Connection**: Ensure MySQL is running and credentials are correct
2. **JavaFX Runtime**: Make sure JavaFX is properly configured in your IDE
3. **Maven Dependencies**: Run `mvn clean install` to resolve dependencies
4. **Port Conflicts**: Ensure MySQL port 3306 is available

### Logging
The application uses SLF4J for logging. Check console output for detailed error information.

## Future Enhancements

- User authentication and authorization
- Advanced search and filtering
- Data export functionality
- Real-time updates
- File storage management
- Reporting and analytics

## License

This project is for educational purposes. Feel free to modify and distribute according to your needs.
