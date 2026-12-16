 Project Architecture

FoodiesAPI follows a layered architecture based on the separation of concerns principle. The application
is divided into multiple layers, where each layer is responsible for a specific part of the backend functionality.

This architecture improves code readability, maintainability, scalability, and makes the application easier to test and extend.

🔄 Application Architecture Diagram


                   Client Layer
              (React Frontend / Postman)
                         |
                         | HTTP Requests
                         | JSON / Multipart Data
                         v
              +----------------------+
              |   Controller Layer   |
              |   REST API Endpoints |
              +----------------------+
                         |
                         | Request Data
                         v
              +----------------------+
              |      DTO Layer       |
              | Request / Response   |
              | Data Transfer Objects|
              +----------------------+
                         |
                         | Validated Data
                         v
              +----------------------+
              |    Service Layer     |
              |   Business Logic     |
              +----------------------+
                    /          \
                   /            \
                  v              v
       +----------------+   +----------------+
       | Repository     |   | AWS S3 Service |
       | Layer          |   | Image Storage  |
       +----------------+   +----------------+
                |                    |
                v                    v
       +----------------+   +----------------+
       |   MongoDB      |   |   AWS S3       |
       | Food Records   |   |  Food Images   |
       +----------------+   +----------------+

  Layer Responsibilities

1. Controller Layer**

- Handles incoming HTTP requests from the frontend or API testing tools.
- Exposes RESTful endpoints for food item operations.
- Receives request data and delegates processing to the Service Layer.
- Returns appropriate HTTP responses to the client.

2. DTO Layer (Data Transfer Object)

- Defines separate objects for transferring data between the client and backend.
- Prevents direct exposure of database entities through API responses.
- Helps maintain a clear separation between external API data and internal database structure.
- Makes request and response data easier to manage.

3. Service Layer

- Contains the core business logic of the application.
- Coordinates operations between the Controller, Repository, and AWS S3 integration.
- Handles food item creation, retrieval, updating, and deletion.
- Manages the image upload process and its association with food records.

4. Repository Layer

- Responsible for communication between the application and MongoDB.
- Uses Spring Data MongoDB to perform database operations.
- Handles saving, retrieving, updating, and deleting food records.
- Reduces the need to write repetitive database access code.

5. MongoDB Database

- Stores food item information such as name, description, category, and price.
- Maintains the food records managed by the application.
- Stores the relevant image reference or URL associated with a food item, where applicable.

6. AWS S3 Integration

- AWS Simple Storage Service (S3) is used for storing food images.
- Image files are uploaded to an S3 bucket instead of being stored directly in MongoDB.
- Unique UUID-based keys are generated to identify uploaded images.
- The corresponding image reference can be associated with the food record.

  Request and Data Flow

The following steps describe how the application processes a food item creation request:

1. The client sends an HTTP POST request containing food details and an image.
2. The Controller Layer receives the request and handles the incoming data.
3. The DTO Layer helps transfer the request data in a structured format.
4. The Service Layer processes the request and coordinates the required operations.
5. The image is uploaded to AWS S3 using a unique UUID-based key.
6. The Repository Layer saves the food information and its associated image reference in MongoDB.
7. The application returns an appropriate response to the client.

For retrieval operations, the application fetches food records from MongoDB through the Repository Layer, processes the data through the Service Layer, and returns the response to the client.

 Benefits of This Architecture

- Separation of Concerns: Each layer has a clearly defined responsibility.
- Maintainability: Changes in one layer can be managed without unnecessarily affecting other layers.
- Scalability: New features such as authentication, order management, and payment integration can be added more systematically.
- Code Reusability: Business logic can be reused across different API operations.
- Database Abstraction:Spring Data MongoDB simplifies database interactions.
- Efficient Image Management: AWS S3 handles image storage separately from the main database.
- Better Testing: Individual layers can be tested independently, making debugging and maintenance easier.
