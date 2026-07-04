# Library Management System

A desktop application for managing library books, members, and borrow/return transactions, built with Java, JDBC, and SQLite. Originally built as a console app, later extended with a Swing GUI.

## Features
- Add and view books with copy tracking (total vs. available)
- Register and view members
- Borrow and return books with automatic availability updates
- GUI with tabbed navigation (Books, Members, Borrow/Return)
- Data persistence using SQLite

## Tech Stack
- Java (JDBC for database connectivity)
- SQLite
- Java Swing (GUI)

## How to Run
1. Clone this repo
2. Download the SQLite JDBC driver from [here](https://github.com/xerial/sqlite-jdbc/releases) and place it in a `lib/` folder
3. Add the jar to your classpath (or configure it in your IDE)
4. Run `LibraryUI.java` for the GUI version, or `Main.java` for the console version

## Screenshots

### Books Tab
![Books Tab](screenshots/books-tab.png)

### Members Tab
![Members Tab](screenshots/members-tab.png)

### Borrow/Return Tab
![Borrow Tab](screenshots/transactions-tab.png)

## What I Learned
- Connecting Java applications to a database via JDBC
- Designing a relational schema with foreign key relationships
- Building a desktop GUI with Swing and wiring it to live data
- Structuring code using the DAO (Data Access Object) pattern

## Future Improvements
- Add search/filter functionality
- Add due-date reminders for overdue books
- Switch to MySQL for multi-user support