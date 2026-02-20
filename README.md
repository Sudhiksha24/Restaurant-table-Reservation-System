## RESTAURANT TABLE RESERVATION SYSTEM
  Overview

The **Restaurant Table Reservation System** is a console-based Java application built using **JDBC and Oracle Database**. It is designed to manage restaurant table inventory and customer reservations while ensuring data integrity and transactional consistency.

The system follows a layered architecture (Controller → Service → DAO → Database), separating business logic from database operations for better maintainability and scalability. It enforces key business rules such as preventing double-booking, validating seating capacity, handling reservation conflicts, and restricting table deletion when active reservations exist.

Core functionalities include adding and managing tables, reserving tables through transactional workflows, cancelling reservations, and maintaining reservation records with proper status tracking (ACTIVE/CANCELLED).

This project demonstrates practical implementation of:

* JDBC connectivity and PreparedStatements
* DAO design pattern
* Transaction management (commit/rollback)
* Custom exception handling
* Relational database design with foreign key constraints

Overall, the application reflects a structured, enterprise-style backend system built using core Java and database fundamentals.

<img width="416" height="458" alt="image" src="https://github.com/user-attachments/assets/9df73de2-42f1-4941-9ef4-53690313fba3" />

