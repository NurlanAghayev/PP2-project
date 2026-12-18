ShelfWise Library Management System
CSCI 1202 - Programming Principles II (Fall 2026)

Team Members:
- Nurlan Aghayev: Model & Requests (shelfwise.model), Synchronized RequestQueue, EventLog<T>/LogEntry/LogLevel/activity.log (shelfwise.service), README.txt, UML Class Diagram, ZIP Packaging
- Aykhan Ahmadzada: Inventory & Desks (InventoryManager, Custom Exceptions, IDesk & Desk Implementations, RequestGenerator Thread)
- Yahya Rza: Console Menu & Save/Load (Main, Input Validation, Stream API Library Statistics, File I/O Persistence, library_save.txt)

Project Structure:
src/
  shelfwise/
    model/       - Book, Genre, RequestType, DefaultCatalog, LibraryRequest hierarchy, RequestFactory
    desk/        - IDesk, CirculationDesk, ReservationDesk, AcademicServicesDesk
    service/     - RequestQueue, EventLog, LogEntry, LogLevel, InventoryManager, RequestGenerator, LibraryStatistics, custom exceptions
    io/          - StatePersistence (Save/Load)
    ui/          - Main (Console Menu)

Requirements:
- JDK 17 or later (standard Java library only)

Compile (from project root):
  javac -d out $(find src -name "*.java")

Run with default catalog and budget:
  java -cp out shelfwise.ui.Main

Run by loading a saved state file:
  java -cp out shelfwise.ui.Main library_save.txt
