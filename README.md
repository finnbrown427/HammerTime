# SENG302 Home Helper Project - Team Z
Welcome to Home Helper! This is a basic project using ```gradle```, ```Spring Boot```, ```Thymeleaf```, and ```GitLab CI```.

## Contributors

- Julia Clade
- Alex McLauchlan
- Caleb Cooper
- Steven Leishman
- Gordon Homewood
- Jack Kuruvilla
- Finn Brown

## Dependencies
- **JDK >= 21**: [Click here to get the latest stable OpenJDK release (as of time of writing)](https://jdk.java.net/21/)
- **Gradle**: [Download](https://gradle.org/releases/) and [Install](https://gradle.org/install/)

## How to run
### 1 - Running the project
From the root directory ...

On Linux:
```
./gradlew bootRun
```

On Windows:
```
gradlew bootRun
```

By default, the application will run on local port 8080 [http://localhost:8080](http://localhost:8080)

### 2 - Using the application
 
#### Default User Credentials
| Username         | Password | Role |
|------------------|----------|------|
| john@example.com | P4$$word | USER |
| jane@example.com | P4$$word | USER |


#### Link to Home Page
To access the Home Helper home page, visit either [http://localhost:8080/home](http://localhost:8080/home) or [http://localhost:8080/](http://localhost:8080/). From there you can log in or register to start making use of the app!

## How to run tests
When the application is built using */.gradlew build*, all tests are automatically run. To manually run the unit tests for the project, you can open a command line interface in the project directory and run:
```shell
./gradlew test
```

## Known Issues
- Dropdown menu stays open on resizing window from small to large
- On Linux machines, if app is restarted while user is logged in, an error will be thrown when the user navigates to the profile page. The user needs to delete cookies and cache to get app working again.

## References

- [Spring Boot Docs](https://docs.spring.io/spring-boot/docs/current/reference/htmlsingle/)
- [Spring JPA docs](https://docs.spring.io/spring-data/jpa/docs/current/reference/html/)
- [Thymeleaf Docs](https://www.thymeleaf.org/documentation.html)
- [Learn resources](https://learn.canterbury.ac.nz/course/view.php?id=17797&section=8)
