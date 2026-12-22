i-Wish executable package

Requirements:
- JDK 21 installed and java available in PATH.
- Apache Derby Network Server/database running at localhost:1527.
- Database name and credentials must match the application configuration.

Run the server first:
  Server\Run-Server.bat

Then run the client:
  Client\Run-Client.bat

Each application folder contains its application JAR and runtime libraries.
Shared is included as a dependency in each lib folder.

This package is built from the existing Maven projects without modifying
source code, pom.xml files, or module-info.java.
