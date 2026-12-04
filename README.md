# Car parking

## The implementation details

- The current implementation assumes one request at a time.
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

## Technical stack

- Java 25, Spring Boot 4.2, Maven. No JPA.
- I've used https://start.spring.io/ initializr to create a base project structure.


