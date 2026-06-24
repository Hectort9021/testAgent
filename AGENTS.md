# AGENTS.md

## Project Goal

Build a small web calculator to test OpenCode capabilities.

The application must allow users to:
- Register or log in.
- Perform basic calculator operations.
- Save each calculation in a database.
- View their own calculation history.

## Teck Stack

### Backend

- Java 25
- Spring Boot 3
- Spring Datab JPA
- H2
- Maven

### Frontend

- React

### Database

- H2

## Backend Rules

- Use constructor injection only.
- Do not use field injection.
- Use UUID primary keys.
- Use DTOs for API inputs/output.
- Do not expose JPA entities directly through REST.
- Use services classes for business logic.
- Keep controlers thin.
- Validate request DTOs with Jakarta Validation.
- Return clear error messages.
- Each entity should have its own audit fields (created_time, modified_time, modified_by)
- No calculation should be performed in here, all calculation should be made in the frontend.

## Frontend Rules

- All the calculation should be perform in the frontend.
- The calculation must be store by teh backend.

## Security Rules

- Use Spring Security.
- Passwords must be hashed with BCrypt.
- Do not store plain-text passwords.
- Login should return JWT token.
- Protected endpoints must require authentication.
- Users can only access their own calculation history.
- It should be one ADMIN user role that can see all the history for all the users.
- Normal users should have the USER role.

## Database Model

Required tables:

### app_user

Fields:

- id UUID primary key
- email unique not null
- password_hash not null
- name
- username
- created_time
- modified_time
- role_id foreign key to role

### role

- id UUID primary key
- name
- code 
- created_by
- created_time
- modified_by
- updated_time

### history
- id UUID primary key
- user_id UUID foreign key to app_user
- expression not null
- operation_type
- created_at

## API Requirements

Required endpoints:

### Auth

- POST /api/auth/register
- POST /api/auth/login

### Calculator

- POST /api/calculations
- GET /api/calculations/history

## Calculator Rules

Supported operations:

- Addition
- Substraction
- Multiplication
- Division

Validation:

- Do not allow division by zero.
- Do not evaluate arbitrary code.
- Do not use Javascript eval.
- Return validation error for invalid expressions.

## Frontend Requirements

Pages:

- Login page
- Register page
- Calculator page
- History page
- Admin page

Rules: 

- Store JWT securely enough for a demo.
- Attach JWT to API requests.
- Show validation errors.
- Show calculation history only for the logged-in user.
- Only ADMIN users can see all users history.
- Admin page to consult for each user and see the history.

## Testing

Create tests for: 

- Calculation service
- Auth service
- History access by user
- Division by zero
- History access by ADMIN user

## Workflow Rules for the agent

Before modifying code:

1. Explain the plan.
2. List files that will be created or modified.
3. Identify risks.

When implementing:

1. Make small changes.
2. Keep the project runnable
3. Prefer simple, readeable code.
4. Do not add unnecessary frameworks.

After implementing:

1. Explain how to run the backend.
2. Explain how to run the frontend.
3. Provide curl examples for register, log and calculation.