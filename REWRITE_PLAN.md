# Virtual Event Platform Rewrite Plan

Status: planning only. No implementation code should be changed until this plan is approved.

## 1. Goal

Rebuild the current JSP/Servlet/MySQL project so it behaves like the original application, but with a much cleaner service layer, safer database handling, consistent model mapping, and fixes for the bugs already visible in the source.

The rewrite will preserve the current user-facing flows and page names where possible, while moving business logic out of JSP scriptlets and into dedicated controller/service/repository code.

## 2. Current Architecture Snapshot

The app is a legacy Java web application built around:

- JSP pages in `WebContent/`
- Servlets in `src/Servlet/`
- DAO classes in `src/Dao/`
- POJO models in `src/Model/`
- A MySQL database named `Virtual_Event_platform`

The current design mixes presentation, business logic, and persistence. Several JSPs perform database writes, stock updates, session updates, and even checkout logic directly in page scriptlets. That makes the app hard to maintain and is also the source of several bugs.

## 3. Feature Inventory To Preserve

The rewritten project must keep these behaviors:

1. User registration with first name, last name, email, and password.
2. User login with cookie/session-based navigation.
3. Admin login shortcut that routes to the organiser dashboard.
4. Public home page and event discovery pages.
5. Browse online events and venue events.
6. View full event details for a selected event.
7. Create online events, including image upload and all event metadata.
8. Create venue events, including image upload and all venue metadata.
9. Choose ticket quantity from the event detail flow.
10. Checkout for online events.
11. Checkout for venue events.
12. Save booking data and payment metadata to the database.
13. Reduce ticket availability after booking.
14. Booking confirmation pages for both event types.
15. Invoice pages for both event types.
16. QR code generation inside the invoice experience.
17. PDF download flow for invoices.
18. User profile view with ordered booking history.
19. Admin/organiser dashboard pages for users, events, about, and payout sections.
20. Delete-user flow from the organiser dashboard.
21. Shared header/navigation and the current page set in `WebContent/`.
22. Error routing via the existing error page pattern.

## 4. Page And Flow Inventory

The rewrite will preserve and rewire the current pages and flows rather than removing them:

- `index.jsp`
- `explore_events.jsp`
- `online_event_detail_view.jsp`
- `venue_event_detail_view.jsp`
- `checkout.jsp`
- `Venue_checkout.jsp`
- `booking_confirmed.jsp`
- `Venue_booking_confirmed.jsp`
- `invoice.jsp`
- `Venue_invoice.jsp`
- `sign_in.jsp`
- `sign_up.jsp`
- `UserLogin.jsp`
- `UserRegister.jsp`
- `create.jsp`
- `create_online_event.jsp`
- `create_venue_event.jsp`
- `organiser_profile_view.jsp`
- `my_organisation_dashboard.jsp`
- `my_organisation_dashboard_events.jsp`
- `my_organisation_dashboard_contact_lists.jsp`
- `my_organisation_dashboard_my_user.jsp`
- `my_organisation_dashboard_about.jsp`
- `my_organisation_dashboard_payout.jsp`
- `deleteUser.jsp`
- `savePDFServlet`
- `ProcessEventServlet`
- `OnlineEventServlet`
- `hello`
- `venueTicket`

## 5. Service-By-Service Breakdown

### `UserDao`

Current role: registration, login validation, user listing, search, delete, and lookup by ID/email.

Bugs and risks:

- Database credentials and JDBC URL are hardcoded.
- Connection/resource cleanup is inconsistent.
- `checkUser()` is used as both login validation and registration duplicate check, but it checks email and password together, so it does not reliably detect duplicate emails.
- `getOneUser()` assumes a row exists and uses scrollable result-set behavior unnecessarily.
- Debug prints leak implementation details.
- Plaintext password handling is present throughout the flow.

Planned fix:

- Split the current behavior into a user repository plus a user service.
- Add `findByEmail()`, `findById()`, `createUser()`, `authenticate()`, `listUsers()`, `searchUsers()`, and `deleteUser()` with clear responsibilities.
- Use try-with-resources everywhere.
- Use email-based uniqueness checks for registration.
- Introduce password hashing for new accounts while planning a safe compatibility path for any legacy data.

### `Online_Event_Dao`

Current role: fetch online events, search online events, filter by date, fetch one event, and read/update inventory.

Bugs and risks:

- `searchEventByName()` returns `List<VenueEvent>` even though it queries `Online_Event`, which is a type mismatch.
- `searchUserByEvent()` builds `OnlineEvent` objects with column indexes that do not match the schema consistently.
- The DAO mixes event read logic and inventory mutation logic.
- Database access is duplicated across methods.
- `getCurrentQuantityByEventId()` and `updateQuantityByEventId()` are not coordinated by a transaction boundary.
- The class depends on hardcoded connection settings.

Planned fix:

- Replace with a dedicated online-event repository and an inventory-aware online-event service.
- Create one row-mapper for the `OnlineEvent` model and use it consistently.
- Make search, date filtering, and single-event lookup type-safe.
- Move stock updates into transactional booking logic.

### `Venue_Event_Dao`

Current role: fetch venue events, search venue events, filter by date, fetch one event, and read/update inventory.

Bugs and risks:

- Exceptions are swallowed and only printed, which hides failures from the caller.
- Several methods duplicate row-mapping logic.
- Connection handling and naming are inconsistent.
- Inventory methods should not be called independently of booking logic.

Planned fix:

- Replace with a venue-event repository plus a venue-event service.
- Introduce one shared mapper for `VenueEvent`.
- Surface failures cleanly instead of silently returning partial results.
- Move stock changes into a transaction-safe booking service.

### `Online_Event_Ticket_Dao`

Current role: save online booking records, save payment details, fetch orders by ID, fetch orders by email, and list all orders.

Bugs and risks:

- Sensitive payment data is stored in the same booking table flow without a clear separation of concerns.
- `insert()` and `insertnew()` are two unrelated write paths that are easy to misuse.
- Booking creation, payment capture, and inventory deduction are not wrapped in one transactional unit.
- The DAO duplicates mapping code for the same table.
- The database and table names are hardcoded.

Planned fix:

- Refactor into `OnlineTicketOrderRepository` plus `OnlineBookingService`.
- Keep one booking creation path and one payment-update path, both explicit and validated.
- Make order creation and stock reduction atomic.
- Centralize row mapping and input validation.

### `Venue_Event_Ticket_Dao`

Current role: same as the online ticket DAO, but for venue events.

Bugs and risks:

- Same transaction and sensitive-data issues as the online ticket DAO.
- Some field ordering in constructors and inserts is difficult to reason about.
- `insertnew()` acts like an UPSERT on payment details and can accidentally overwrite prior data.
- Payment and order lookup logic is not isolated from inventory logic.

Planned fix:

- Split into a venue booking repository and a venue booking service.
- Make booking creation explicit and transactional.
- Keep a single source of truth for field ordering and mapping.
- Prevent accidental overwrite of unrelated order data.

### `ProcessEventServlet`

Current role: create venue events and upload event images.

Bugs and risks:

- Uses an absolute Windows file path, which makes the app non-portable.
- Reads uploaded files using `is.available()`, which is not a safe way to stream file content.
- Parses date strings manually in the servlet.
- Contains direct JDBC code instead of delegating to a service.
- Lacks strong validation and error reporting.

Planned fix:

- Move event creation into a venue-event service.
- Use a configurable upload directory.
- Stream file uploads safely.
- Validate all fields before persistence.

### `OnlineEventServlet`

Current role: create online events and upload event images.

Bugs and risks:

- Same portability and file-upload problems as `ProcessEventServlet`.
- Reads and logs extra request parameters that are not clearly used.
- Direct database access is embedded in the servlet.
- Field naming suggests a hosting/event-type mismatch that needs normalization.

Planned fix:

- Delegate to an online-event service.
- Normalize the host/type fields and persist them consistently.
- Use configurable storage paths and validation.

### `HelloServlet`

Current role: store online checkout payment details.

Bugs and risks:

- Depends on a session `orderId` with weak null handling.
- Accepts payment form data without clear validation.
- Performs checkout persistence directly through the DAO.

Planned fix:

- Replace with a booking controller that validates the session and order state first.
- Move to a booking service that controls the transaction.
- Fail gracefully when the checkout session is incomplete.

### `Venue_Event_Ticket_Servlet`

Current role: store venue checkout payment details.

Bugs and risks:

- Same session and validation issues as `HelloServlet`.
- Parses card expiry directly in the servlet without strong error handling.
- Booking flow is too coupled to the JSP session state.

Planned fix:

- Use the same booking service pattern as the online checkout flow.
- Centralize payment validation and expiration parsing.

### `SavePDFServlet`

Current role: persist generated PDF content to a temporary file and return the server path.

Bugs and risks:

- Returns a filesystem path rather than a user-facing download response.
- Writes to a temp file without a cleanup strategy.

Planned fix:

- Turn this into a real file-export/download endpoint or remove it if PDF generation can happen fully in the browser.
- Keep the invoice download behavior, but make it predictable and safe.

## 6. Known Bugs Identified During Analysis

The following bugs are visible in the current source and should be fixed in the rewrite:

1. Registration uses `checkUser()` even though it validates both email and password, which allows duplicate emails to slip through.
2. Login and registration are implemented in JSP scriptlets instead of dedicated controllers.
3. Several forms submit using GET instead of POST, exposing sensitive data in URLs.
4. `checkout.jsp` and `Venue_checkout.jsp` decrement ticket counts while rendering the page, not after a successful purchase.
5. Refreshing checkout pages can reduce inventory multiple times.
6. Checkout pages assume `session` values like `id` and `orderId` always exist.
7. Online and venue checkout flows do not safely validate quantity, availability, or payment input.
8. Hardcoded DB credentials and absolute upload paths make the app environment-specific.
9. `ProcessEventServlet` and `OnlineEventServlet` use unsafe file-copy logic for uploads.
10. `Online_Event_Dao.searchEventByName()` returns the wrong model type.
11. `Online_Event_Dao.searchUserByEvent()` uses mismatched column mapping.
12. `UserDao.getAllUserData()` does not consistently close JDBC resources.
13. `deleteUser.jsp` performs deletion via a JSP page with minimal safeguards.
14. Dashboard edit flows reference a non-existent or mismatched endpoint.
15. Some JSPs contain malformed or inconsistent markup and duplicated page wrappers.
16. Invoice generation is coupled to live JSP state and hardcoded sample values in places.
17. The PDF save flow returns a temp path rather than a proper download response.
18. Debug `System.out.println()` calls are scattered throughout the codebase.

## 7. Proposed Rewritten Folder Structure

The rewrite will keep the same runtime stack, but reorganize the code into a layered structure:

```text
src/main/java/com/virtualeventplatform/
  config/
  controller/
  dto/
  exception/
  model/
  repository/
  service/
  service/impl/
  util/

src/main/webapp/
  WEB-INF/
    views/
      auth/
      events/
      booking/
      invoice/
      dashboard/
      error/
  assets/
    css/
    js/
    images/
    uploads/
      online-events/
      venue-events/
```

Target responsibilities:

- `controller`: servlet entry points and request routing.
- `service`: validation, orchestration, booking transactions, and business rules.
- `repository`: all SQL and JDBC row mapping.
- `model`: persistent domain objects.
- `dto`: request and response payloads used by forms and views.
- `util`: database, file upload, date parsing, PDF, and formatting helpers.

## 8. Architectural Decisions And Tradeoffs

1. Keep the current Java Servlet/JSP/MySQL stack for fidelity and lower migration risk.
2. Move all business logic out of JSP scriptlets and into services/controllers.
3. Use repositories for all JDBC access and keep row mapping in one place per table.
4. Make booking, payment capture, and inventory deduction transactional so tickets cannot be oversold by refresh or concurrency.
5. Replace hardcoded database settings and file paths with environment-driven configuration.
6. Preserve the existing page names and navigation so the rewrite behaves like the original project from the user’s point of view.
7. Improve security where possible, especially around password handling, request methods, and sensitive checkout flows.

## 9. Phased Implementation Roadmap

### Phase 1: Core Setup

- Create the new package structure.
- Add central database configuration.
- Add shared utilities for date parsing, file upload, and response handling.
- Add shared error handling and logging scaffolding.
- Keep legacy routes available while the rewrite lands.

### Phase 2: Services And Repositories

- Rewrite user, online-event, venue-event, online-booking, and venue-booking repositories.
- Introduce service classes to validate inputs and coordinate database work.
- Remove duplicated JDBC code.
- Add transaction handling for booking and inventory updates.

### Phase 3: Features And UI Wiring

- Rewire registration and login flows to the new controllers.
- Rewire event creation flows to the new services.
- Rewire event listing and detail pages to use clean service calls.
- Rewire checkout flows so they create orders safely and only then reduce inventory.
- Rewire invoice and PDF flows.
- Preserve current page navigation and visible content while removing scriptlets.

### Phase 4: Testing, Cleanup, And Polish

- Add tests for service behavior, repository mappings, and critical booking rules.
- Validate duplicate registration, login, event creation, checkout, and inventory reduction.
- Confirm every page and route still works.
- Remove debug output, stale code paths, and any dead JSP logic.
- Verify the project is ready for production-style deployment with documented setup.

## 10. Acceptance Criteria

The rewrite will be considered complete when:

- Every feature listed above still works.
- The service layer is separated cleanly from JSP presentation code.
- All identified bugs are fixed or explicitly documented with a safe workaround.
- Ticket counts are updated atomically and cannot be decremented by page refresh.
- Database credentials and upload paths are configurable.
- The project builds and deploys cleanly in the local environment.
- The app has a clear, maintainable folder/module structure.

## 11. Next Step

If you approve this plan, I will start Phase 1 and begin the implementation rewrite.
