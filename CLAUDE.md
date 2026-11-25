# Project description

This project is a microservice to calculate quotes on language courses provided to students.
A student wants to spend some weeks or months learning a language in a foreign (destination) country so she
needs a quote for the whole service.

The complete service always include a language course, and maybe some other services, such as
an accommodation for that period, insurance (health and accident), transportation from/to the airport
to/from the accommodation place. The flights are never included in the quote.

# Architecture

This project follows the hexagonal architecture. The code is distributed among the folders:
- domain: it contains the domain objects. These follows the Domain Driven Design (DDD) principles.
- application: it contains the application services and the input and output ports
- adapter: it contains the input adapters (REST Controllers) and output adapters (JPA repositories) and infrastructure code
