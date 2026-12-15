# i-Wish 🎁

A Java-based desktop application that allows users to create personalized wishlists, connect with friends, and contribute together to purchase gifts.

i-Wish makes gift-giving more collaborative by enabling friends to view each other's wishlists, contribute toward desired gifts, and celebrate together when a gift is fully funded.


## 📌 Project Overview

i-Wish is a centralized gift-sharing platform designed to make gift-giving easier, more interactive, and collaborative.

Users can:
- Create personal accounts and manage their profiles.
- Add friends and send or receive friend requests.
- Browse a gift catalog and build personalized wishlists.
- Explore their friends' wishlists.
- Contribute financially to help friends purchase their desired gifts.
- Communicate through private one-to-one chats.
- Create secret group chats with other contributors to coordinate surprise gifts.
- Receive notifications about contributions and gift completion.
- Celebrate fully funded gifts through a special video notification.

The application follows a **Client-Server Architecture**, where all client requests are processed by the central server, which handles business logic and database operations.


## ✨ Key Features

### 🔐 User Authentication
- User registration and login.
- Secure password hashing.
- Profile management.

### 👥 Friends Management
- Search for users.
- Send, accept, and decline friend requests.
- View and manage friends.

### 🎁 Wishlist Management
- Browse the gift catalog.
- Add gifts to personal wishlists.
- Edit and delete wishlist items.
- View friends' wishlists.

### 💰 Gift Contributions
- Contribute money toward friends' desired gifts.
- Track gift funding progress.
- Notify contributors when funding milestones are reached.
- Automatically detect when a gift is fully funded.

### 💬 Chat System
- Private one-to-one messaging.
- Secret group chats for gift contributors.
- Persistent local chat history.

### 🔔 Notifications & Celebrations
- Receive notifications about gift contributions.
- Get notified when a gift is fully funded.
- Watch a celebration video when a gift is completed.

### 🎂 Birthday Feature
- Set birthday information.
- Allow accepted friends to view birthdays.

## 🛠️ Technologies & Tools

### Programming Language
- **Java** – Core programming language used for client-side and server-side development.

### Frontend Development
- **JavaFX** – Building the desktop application's graphical user interface.
- **FXML** – Defining UI layouts and screen structures.
- **CSS** – Styling and customizing the application's interface.
- **Scene Builder** – Designing and editing JavaFX interfaces visually.

### Backend Development
- **Java Sockets** – Enabling communication between clients and the central server.
- **Multithreading** – Handling multiple client connections simultaneously.
- **JDBC** – Connecting the server to the database and executing SQL queries.

### Database
- **MySQL** – Storing user accounts, friendships, wishlists, contributions, notifications, and chat information.

### File Handling & Multimedia
- **Java I/O** – Saving and loading local chat history.
- **JavaFX MediaPlayer** – Playing gift-completion celebration videos.

### Development & Collaboration Tools
- **Apache Maven** – Project build and dependency management.
- **NetBeans IDE** – Development environment.
- **Git & GitHub** – Version control and collaborative development.
- **Trello** – Task management and team coordination.
- **Figma** – UI/UX design and prototyping.


## 🏗️ System Architecture

i-Wish follows a **Centralized Client-Server Architecture**, where all communication between users is managed through a central server.

The system consists of three main components:

### 1. Client (JavaFX)
- Provides the graphical user interface.
- Allows users to interact with application features.
- Sends requests to the server through socket connections.
- Receives responses and real-time updates from the server.
- Handles UI updates without blocking the JavaFX Application Thread.

### 2. Server (Java)
- Acts as the central communication and processing layer.
- Handles multiple client connections using a separate thread for each client.
- Processes incoming requests through request handlers, services, and DAOs.
- Applies business logic and validates user operations.
- Manages online users and pushes notifications and chat messages.
- Communicates with the database using JDBC.

### 3. Database (MySQL)
- Stores application data, including users, friendships, wishlists, contributions, and notifications.
- Maintains chat membership and other relational data.
- Ensures data consistency through database transactions.

### Communication Flow

All client requests follow this flow:

**Client → Socket Connection → Server → Request Handler → Service → DAO → MySQL Database**

The server processes the request and sends the appropriate response back to the client.

**Important Design Principle:** Clients never communicate directly with each other or access the database. All requests and data operations are handled exclusively by the central server.

## 🗄️ Database Design

i-Wish uses **MySQL** as its relational database management system.

### Database Tables

| Table | Description |
|---|---|
| `users` | Stores user accounts, full names, email addresses, hashed passwords, avatar references, and birthday information. |
| `friend_requests` | Manages friend requests and friendship relationships. |
| `catalog_products` | Stores available gift catalog products. |
| `wishlist_items` | Stores wishlist items with snapshots of product information. |
| `contributions` | Records financial contributions toward wishlist items. |
| `notifications` | Stores user notifications and gift funding progress. |
| `chats` | Stores private conversations and secret gift chats. |
| `chat_participants` | Defines the users participating in each chat. |

### Database Design Considerations

- **Calculated Funding:** Collected amounts and funding percentages are calculated from contribution records.
- **Data Integrity:** Transactions prevent simultaneous contributions from exceeding the target price.
- **Password Security:** Passwords are hashed on the server before storage.
- **Product Snapshots:** Wishlist items preserve product information even if the catalog changes.
- **Avatar Requirement:** The `avatar_url` column in the `users` table is `NOT NULL`.
- **Birthday Privacy:** Birthdays are visible only to accepted friends.
- **Chat Privacy:** Secret gift chats are accessible only to contributors, excluding the gift owner.

### Entity Relationship Diagram (ERD)

The ERD illustrates the relationships between the eight database tables.

![i-Wish Database ERD](ERD_IWISH_updated.png)

## 👩‍💻 Team Contributions

### UI Development Contributions

The following table highlights each team member's contribution to the JavaFX user interface development.

| Team Member | UI Contributions |
|---|---|
| **Heba Abdelhady** | Register Screen, Login Screen, My Wishlist Dashboard, Friend's Wishlist Screen |
| **Shaimaa** | Notifications Screen, Contribution Screen, Video Notification Screen |
| **Omar Tamer** | Chat Screen, Navigation Bar, Profile Screen |
| **Hossam** | Gift Catalog Screen, Edit Screen, Wishlist CRUD (FXML), Catalog CRUD (FXML) |

## 📂 Project Structure

The project is organized into separate modules to maintain a clear separation of responsibilities between the client, server, shared components, and database.

```text
I-Wish/
│
├── Client/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/
│   │   │   └── resources/
│   │   │       ├── fxml/
│   │   │       ├── css/
│   │   │       ├── images/
│   │   │       ├── icons/
│   │   │       └── fonts/
│
├── Server/
│   └── src/
│
├── Shared/
│   └── src/
│
├── Database/
│   └── schema.sql
│
├── Documentation/
│   ├── ERD_IWISH.png
│   └── Implementation-Plan.md
│
└── README.md
```

## 🔄 Core Application Workflows

### 1. User Registration & Authentication
Users create accounts and log in securely. The server validates credentials and manages authenticated client connections.

### 2. Friend Request Workflow
Users can browse other registered users, send friend requests, and accept or decline incoming requests.

### 3. Wishlist Management
Users browse the gift catalog and add products to their personal wishlists. They can also update or remove wishlist items.

### 4. Gift Contribution Workflow
Friends can contribute toward wishlist items. The server validates each contribution, records it in the database, and calculates the funding progress.

### 5. Gift Completion Workflow
When the total contributions reach the target price:
- The server marks the wishlist item as completed.
- Contributors receive completion notifications.
- The gift owner receives a special notification containing a celebration video.

### 6. Chat Workflow
Users communicate through private chats. Contributors can also join secret gift chats associated with specific wishlist items to coordinate surprise gifts.
