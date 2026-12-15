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
