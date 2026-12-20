# Authentication and account roles

The application uses SalesPoint's `UserAccountManagement`, `UserAccount`, and `Role` model. Employee codes are SalesPoint usernames. SalesPoint owns password hashing, persistence, enabled/disabled state, role persistence, and the `UserDetailsService` used by Spring Security. The two persisted SalesPoint roles are `MANAGER` and `SALES_STAFF` (exposed as `ROLE_MANAGER` and `ROLE_SALES_STAFF` authorities).

## First manager account

Set these environment variables before starting the application:

- `APP_BOOTSTRAP_MANAGER_EMPLOYEE_CODE`
- `APP_BOOTSTRAP_MANAGER_PASSWORD` (8–72 characters)
- `APP_BOOTSTRAP_MANAGER_FULL_NAME` (optional; defaults to `Quản lý`)

The initializer creates the manager only when both credentials are present and the employee code does not already exist. SalesPoint encodes the password. No built-in password is provided. Remove the bootstrap credentials from the environment after initial setup.

The datasource must point to the configured MySQL database before startup. Account records are stored in the `user_accounts` table and are created/updated by JPA.

## Access policy

- `/accounts/**` and `/manager/**`: manager only.
- `/sales/**`: manager or sales staff.
- `/login`: public; all other routes require authentication.
- Logout is a POST request and invalidates the session.

The account management screen lets a manager create and edit employee accounts, assign either SalesPoint role, and deactivate/reactivate accounts through `UserAccountManagement`. Password changes also go through SalesPoint. The SalesPoint account stores the employee code, first name, last name, role, password, and enabled state. A small `EmployeeProfile` extension stores phone, gender, and address, which are not fields in SalesPoint's account aggregate.
