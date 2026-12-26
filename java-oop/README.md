# Tablemate — Object-Oriented Java Programming Project

A pure **Core Java OOP** conversion of the Tablemate Hotel Pre-Ordering & Table Reservation System. Instead of Node.js and MySQL, this version uses Java's built-in `HttpServer` (`com.sun.net.httpserver.HttpServer`), object-oriented domain modeling, file streams for persistence, and pure-Java JSON/auth utilities—while serving the exact Tablemate web UI.

---

## How to Compile & Run

From `/Users/ak/hotelorderingsystem/java-oop`:

```bash
# Compile all Java source files (including MySQL JDBC driver)
mkdir -p out
/opt/homebrew/opt/openjdk/bin/javac -cp "lib/*" -d out $(find src -name "*.java")

# Start the server on port 3000 (connects to MySQL via JDBC + File I/O fallback)
/opt/homebrew/opt/openjdk/bin/java -cp "out:lib/*" com.tablemate.app.Main 3000
```

Then open **[http://localhost:3000](http://localhost:3000)** in your browser.

*(Optional)* Reset and reseed data from scratch:
```bash
/opt/homebrew/opt/openjdk/bin/java -cp "out:lib/*" com.tablemate.app.Main 3000 --reseed
```

---

## Syllabus Concept Mapping (Units 1 – 5)

| Unit | Syllabus Topics | Where Used in `java-oop/` |
| :--- | :--- | :--- |
| **1** | Primitive types, type casting, 1D arrays, classes, constructors, `this`, method overloading, access control, `static`, `final`, Stack, CLI args | `BaseEntity`, `Restaurant`, `MenuItem`, `Reservation` (overloaded constructors/methods), `DistanceCalculator` (casting + `static`), `ActionHistoryStack` (1D array Stack), `Main` (CLI `args[]`) |
| **2** | Inheritance (`super`), method overriding, Dynamic Method Dispatch, abstract classes, `final` with inheritance, packages, interfaces (`default`, `static`, `private` methods) | 9 packages under `com.tablemate.*`; abstract `Person` (`final getIdentityTag()`, `abstract getDashboardRoute()`) -> `Customer`, `PartnerOwner`, `AdminUser`; `Identifiable` (`default`, `static`), `Auditable` (`default`, `static`, `private`), `Persistable` |
| **3** | User-defined exceptions, `try`/`catch`, multiple `catch`, nested `try`, `throw`, `throws`, `finally`, built-in exceptions, String handling | `TablemateException`, `InvalidInputException`, `UnauthorizedAccessException`, `ResourceNotFoundException`, `DuplicateBookingException`; `ApiRouter` & `FilePersistenceManager`; `SimpleJson` (`String`, `length()`, `charAt()`, `substring()`, `indexOf()`, `StringBuilder`) |
| **4** | Multithreading (`Thread`, `Runnable`, main thread, `isAlive()`, `join()`, priority, `synchronized`), `FileInputStream`, `FileOutputStream`, `BufferedInputStream`, `BufferedOutputStream`, Enums, Type Wrappers & Autoboxing | `ActivityLoggerThread` (`Runnable`), `SlotMonitorThread` (`Thread`), `DataStore` (`synchronized`), `FilePersistenceManager` & `StaticFileHandler` (all 4 stream classes), `UserRole`/`TableStatus`/`BookingStatus`/`MenuCategory` enums, `AdminService` (`Integer`/`Double` autoboxing) |
| **5** | Generics (single & two type parameters), `List`, `Set`, `Queue`, `ArrayList`, `LinkedList`, `HashSet`, `TreeSet`, `HashMap`, `TreeMap`, `Iterator`, user-defined classes in collections | `Repository<K, V extends Identifiable>` (`HashMap`, `TreeMap`, `Iterator`), `ApiResult<T>`, `ActionHistoryStack<T>`, `DataStore` (`HashSet<String>`, `TreeSet<String>`, `Queue<String>` via `LinkedList`), `ArrayList` across services & `Reservation` |
