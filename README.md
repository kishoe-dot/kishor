# Kishor Todo

A simple Todo List web application using Java Servlets (backend) and HTML/CSS/JS (frontend).

Features
- Add, view, edit, complete/undo, and delete tasks
- Persisted using embedded H2 database (file-based -> ./data/todos.mv.db)
- REST-like API implemented with a single servlet

Build & run

Requirements: Java 11+, Maven

To run using the embedded Jetty plugin (development):

mvn clean package
mvn jetty:run

Open http://localhost:8080/

Production: build a WAR and deploy to any servlet container (Tomcat, Jetty, etc.)

Notes
- H2 database files are created under the project ./data directory. It's ignored in .gitignore.
- The API root is /api/todos

