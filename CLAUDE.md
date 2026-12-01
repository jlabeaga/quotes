# Project description

This project is a microservice to calculate quotes on language courses provided to students.
A student wants to spend some weeks or months learning a language in a foreign (destination) country so she
needs a quote for the whole service.

The complete service always include a language course, and maybe some other services, such as
an accommodation for that period, insurance (health and accident), transportation from/to the airport
to/from the accommodation place. The flights are never included in the quote.

# Business rules

- The destination country (`destinationCountry`) is the country of the school that provides the course.
- The prices of all the products (course, accommodation, insurance, transports) are always expressed in the
  currency of the destination country, so the quote amounts are in that currency.
- The student's country of residence (`countryOfResidence`) determines the target currency: the quote amounts
  are also converted to the currency of that country, so the student can see what prices she should consider
  for the products.
- The conversion is done by the external currency converter service (`GET /api/cc`, OpenAPI spec at
  `http://localhost:8081/v3/api-docs`), called from the application layer (`QuoteService`) through an output port.
  The domain never calls it.
- The converted amounts are an enrichment of the quote: if both currencies are the same, or the converter is
  not available, the quote is still returned, without the converted amounts.

# Architecture

This project follows the hexagonal architecture. The code is distributed among the folders:
- domain: it contains the domain objects. These follows the Domain Driven Design (DDD) principles.
- application: it contains the application services and the input and output ports
- adapter: it contains the input adapters (REST Controllers) and output adapters (JPA repositories) and infrastructure code
