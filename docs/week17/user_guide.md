# Pet Veterinary Clinic — User Guide

## 1. Open the clinic system

Open the application URL supplied by the maintainer. For the local release rehearsal, use `http://localhost:8080/`. The sign-in page is served by the Spring Boot application.

Use the application username and password provided privately by the maintainer. Do not enter MySQL administrator or runtime database credentials in the website.

## 2. Roles

**Manager** can view and manage pet and appointment records. Manager actions include registering a pet, editing a pet, deleting a pet when policy permits, booking an appointment, editing an appointment and cancelling an appointment.

**Reader** can view clinic records and details. Reader accounts cannot create, update, or delete records. The API checks the role on the server; hiding a button in the browser is not the security control.

## 3. Sign in and sign out

1. Enter your application username and password.
2. Select **Sign in**.
3. Check the displayed username and role before changing data.
4. Select **Sign out** when finished, especially on a shared computer.

The application uses a server-side session. The browser restores an existing valid session after refresh. Signing out invalidates the session.

## 4. Pets

The Pets section displays pet name, microchip number, species, breed, owner, and available actions. The table supports paging; use **Previous** and **Next** to move between pages. Use **Refresh list** after a change.

A Manager can register a pet by entering a unique microchip number, name, species, breed, non-negative age, and selecting an existing owner. Required fields must be completed. The server validates the values even if a browser-side check is bypassed.

Use **View** to open a pet detail. The detail view shows pet information, owner name and phone number, appointment history, and vaccination history.

Use **Edit** to load a pet into the form, change the permitted fields, and save. Verify the updated values in the refreshed list or detail view.

A pet with appointment or vaccination history cannot be deleted. The application/database relationship rules protect historical records; a conflict message means the deletion was rejected and the pet record should remain.

## 5. Appointments

The Appointments section displays appointment information and actions. To book an appointment:

1. Choose today or a future date.
2. Select a pet.
3. Wait for veterinarian availability to load for the chosen date.
4. Select a veterinarian with an available slot.
5. Enter a reason for the visit.
6. Select **Book appointment**.

A successful booking reserves one available slot and inserts the appointment in one database transaction. If a later step fails, the capacity change should roll back with the appointment insert.

To edit an appointment, select its Edit action, update the date/pet/veterinarian/reason and save. The application adjusts old and new schedule capacity in one transaction.

To cancel an appointment, select Cancel and confirm. The application removes the appointment and restores the reserved slot in one transaction.

## 6. Search, filters and reports

The API supports pet species and name search, and the interface uses a paginated pet list. SQL reports are provided by the database views installed through the paired INFOMAN1 release. Ask the maintainer for the approved report procedure and do not modify the view or base tables directly.

## 7. Validation and messages

- Required values must be supplied.
- Age must be zero or greater.
- Appointment date must be today or a future date.
- Duplicate microchip values or invalid relationships are rejected.
- A veterinarian must have a configured schedule and remaining capacity.
- A Reader attempting a write receives an access-denied response.

When an error appears, note the action, message and approximate time. Do not send passwords, browser cookies or CSRF tokens in a support request.

## 8. Keyboard and small-screen use

Use Tab to move forward through controls and Shift+Tab to move backward. Focused fields have a visible outline. Buttons can be activated with Enter or Space. On a narrow screen, forms stack vertically and tables may scroll horizontally.

## 9. Data and privacy

Use only approved clinic test data in the assessment environment. Sign out on shared devices. Do not share account passwords or database credentials. The browser must never connect directly to MySQL.
