# ChocApp API Specification

## Auth Service
- `POST /auth/login`: Authenticate user.
- `POST /auth/register`: Register new user with profile data.
- `GET /auth/me`: Get current user profile.
- `PUT /auth/profile`: Update profile info (phone, profile pic).

## Vehicle & Documents Service
- `GET /vehicles`: List all vehicles registered to the user.
- `GET /vehicles/{id}/documents`: Get SOAT, Technomechanical, and License info for a specific vehicle.
- `GET /documents/{id}/download`: Get PDF URL for a specific document.

## Incident Service
- `POST /incidents`: Report a new incident (Form data + Images).
- `GET /incidents`: List all user incidents (My Crashes).
- `GET /incidents/{id}`: Detailed incident information.
- `PUT /incidents/{id}/export`: Generate and get PDF report.

## Notification Service
- `GET /notifications`: List all user notifications.
- `PUT /notifications/{id}/read`: Mark notification as read.

## Support Service
- `GET /support/emergency-contacts`: Get list of national and insurance emergency numbers.
- `GET /support/workshops`: Get nearby authorized workshops.
