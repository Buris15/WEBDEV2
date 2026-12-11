# Pet Veterinary Clinic — User Guide

## 1. Open the system

For a local release rehearsal, open `http://localhost:8080/` after the Spring Boot application has started. Use the application username and password provisioned by the project maintainer. Do not enter MySQL administrator/runtime credentials in the website.

## 2. User roles

**Manager** can view and manage pet and appointment records, subject to validation and relationship rules.

**Reader** can view clinic records but cannot create, update, or delete them. The backend enforces this restriction; hiding a button is not the security control.

## 3. Sign in and sign out

1. Enter your application username and password.
2. Select **Sign in**.
3. Confirm the signed-in account and role.
4. Select **Sign out** when finished, especially on a shared computer.

The application uses a server-side session. Signing out invalidates the session.

## 4. Dashboard

The dashboard is the main navigation point for the clinic system. Use the navigation links to move between pet and appointment management. Dashboard summary cards display the information supported by the current frontend release.

## 5. Manage pets

The Pets section displays pet records. A Manager can register a pet using a unique microchip number, name, species, breed, non-negative age, and an existing owner.

Use the detail action to view a pet. The versioned pet detail endpoint can include owner information, appointment summaries, and vaccination summaries.

Use Edit to change permitted pet details and save the update. Refresh the list to verify the result.

A pet with appointment or vaccination history may not be deletable. The application/database relationship rules protect historical records. If the server returns a conflict, the record should remain.

## 6. Manage appointments

To book an appointment:

1. Choose today or a future date.
2. Select a pet.
3. Allow veterinarian availability for the selected date to load.
4. Choose a veterinarian with an available slot.
5. Enter a reason for the visit.
6. Submit the booking.

A successful booking reserves one available slot and creates the appointment in a transaction.

To update an appointment, open its Edit action, update the permitted details, and save. The application adjusts old and new capacity in the transaction.

To cancel an appointment, use the cancel action and confirm. The application removes the appointment and restores the reserved slot in the same transaction.

## 7. Search, filters, pagination, and reports

The API supports pet species/name filtering and a paginated pet read endpoint. The user interface may expose only the controls included in the current frontend build. SQL reports are provided by the INFOMAN1 database views, not a dedicated `/api/reports` endpoint in the inspected source.

## 8. Validation and errors

- Required values must be provided.
- Pet age must be zero or greater.
- Appointment date must be today or a future date.
- Duplicate microchip numbers and invalid relationships are rejected where enforced by the database/application.
- A veterinarian must have an applicable schedule and remaining capacity.
- A Reader attempting a write receives an access-denied response.
- Missing resources return a not-found response.

When an error appears, record the action and message for support. Do not include passwords, session cookies, or CSRF tokens in a support request.

## 9. Data and privacy

Use fictional assessment data. Sign out on shared devices. Do not share passwords or database credentials. The browser must never connect directly to MySQL.
