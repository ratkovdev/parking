# Car parking

## The implementation details

- The app can run single-threaded or thread-safe for concurrent clients
- InMemoryParkingRepository uses a plain HashMap (parking session tracker) and BitSet (parking spaces pool) without
  locking.
- Storage sits behind the ParkingRepository interface, so the implementation can be swapped without touching the
  service, controller or tests
- Switching to concurrent ready version is a configuration change. Only the parkingRepository bean in AppConfig changes
- Basic request field validations were added
- Basic business exception added, all inherited from ParkingException class
- Error response preserves the same structure for all exceptions.
- The tests cover basic logic, and they should definitely be expanded.
- Swagger has been added to make manual testing convenient.

## The Assumptions

- One shared pool of spaces for all vehicle types
- Capacity is set in configuration
- Spaces are numbered from 1 to the capacity
- A registration can be parked only once at a time
- Reg numbers must be in the format like AA12BBB
- Each started minute is charged in full
- A 1 dollar surcharge is added for every completed 5 billed minutes and rounded to 2 decimal places

## How to start the app

- ./mvnw spring-boot:run
- The app starts on http://localhost:8080.
- Swagger UI on http://localhost:8080/swagger-ui.html.

## Main challenges

- Time. The charge depends on elapsed time, which brings two problems:
    - Daylight saving. Times are stored as Instant (UTC), so a stay is always billed for the real time that passed.
    - Testability. An injected Clock (ClockHelper.java) lets tests control time.
- Identifying a car. The registration is the only key.
- Each park or bill changes both the map of parked cars and the set of occupied spaces. That's simple with one request
  at a time, but under concurrent requests the three operations (check, allocate, save) must happen as one.
- It was hard to "Keeping it small." and within the 2 hour timeframe

## Concurrency

- Each park or bill changes both the map of parked cars and the set of occupied spaces. Under concurrent requests the
  three operations (check, allocate, save) must happen as one.
- I've made my repo methods `synchronized`. My  `SynchronizedParkingRepository` wraps `InMemoryParkingRepository` so I
  can easelly switch between the implementations using `parking.thread-safe` property.
- It was easy to make it thread-safe but not easy to test because I'm not so experienced with concurrency. I considered
  several options like:
    - https://www.baeldung.com/java-testing-multithreaded
    - https://stackoverflow.com/questions/1609126/how-can-i-effectively-test-unit-integration-concurrent-code-in-java
    - https://www.baeldung.com/java-countdown-latch
- So I decided to go with the CountDownLatch implementation because this gives far more collisions than submitting
  tasks
  one by one (Runnable approach). I added `SynchronizedParkingRepositoryTest` almost written by Claude.

## Technical stack

- Java 25, Spring Boot 4.2, Maven. No JPA.
- I've used https://start.spring.io/ initializr to create a base project structure.


