PayFlow - Conceptual Write-up

1) Request lifecycle (POST /users):
When the client sends POST /users the HTTP request reaches the embedded servlet container (Tomcat). The DispatcherServlet receives the request and consults Handler Mappings to select the UserController#create endpoint. The HandlerAdapter invokes the controller method, which deserializes the JSON request into a User object and forwards it to the UserService. The service uses Spring Data repositories to persist the entity and the controller returns an HTTP response which DispatcherServlet sends back to the client.

2) Serialization of JSON to Java:
Spring uses HttpMessageConverters (Jackson JSON converter on the classpath) to convert JSON into Java objects. Jackson maps JSON property names to Java fields using standard naming; it expects camelCase keys by default and can be configured to accept snake_case. If the JSON key is "upi_id" while the Java field is "upiId", Jackson will not bind it unless a naming strategy or @JsonProperty("upi_id") annotation is used.

3) Spring Boot features used:
- Embedded server: an embedded Tomcat is started automatically when running the application (see Application main class and logs showing Tomcat startup).
- Auto-configuration: DataSource, JPA, and H2 console are auto-configured from dependencies and application.properties so no manual wiring is required.
- Production-ready defaults: sensible defaults such as logging, health-ready patterns, and sensible Hibernate properties are provided out of the box.

4) Spring vs Spring Boot:
Using plain Spring would require manual configuration of the servlet container, DataSource, JPA EntityManagerFactory, transaction manager, and wiring repositories and controllers. Spring Boot consolidates those concerns with starters and auto-configuration, reducing boilerplate and delivering a runnable jar quickly.

5) Stateless REST:
Stateless means each request contains all necessary information; the server does not store client session state between requests. This allows requests to be processed by any server instance behind a load balancer, which is essential for scaling PayFlow horizontally. If state was stored in memory, requests could be routed to the wrong server and data would be inconsistent.

6) Persistence vs in-memory list:
Storing transactions in an in-memory List would lose all records when the server restarts and would not be shared between multiple server instances. For a payments app this is unacceptable because transaction history must be durable and consistent; using a database (H2 here) provides persistence and reliable querying.

