# 🔐 Spring Security with JWT (Token-Based Authentication)

This project demonstrates a **Spring Security** implementation using **JWT (JSON Web Token) authentication** and **MySQL** as the persistence layer.

The backend is designed to be consumed by an **Angular frontend** (or any REST client such as Postman).

---
<br/>


## 📦 Tech Stack

- Java 17+
- Spring Boot
- Spring Security
- JWT (JSON Web Token)
- MySQL 8.4 (Docker)
- Angular / Postman (client)
- Stateless authentication (JWT token in `Authorization` header)

---
<br/>


## 🚀 Getting Started

### STEP-1: Start MySQL using Docker

```bash
   docker run -d -p 3306:3306 --name sumitbankdb -e MYSQL_ROOT_USERNAME=root -e MYSQL_ROOT_PASSWORD=root -e MYSQL_DATABASE=sumitbankdb mysql:8.4
```

### STEP-2: Start the Spring Boot application

- Open the project in **IntelliJ IDEA**
- Run the main Spring Boot application
- Application will start on **http://localhost:8080**

---
<br/>


## 🔁 API Usage Flow

### STEP-1: Register a New User

```bash
   POST:  localhost:8080/register
   Body:  {
            "email": "sumit@example.com",
            "password": "password123",
            "name": "Sumit 101",
            "mobileNumber": "9876543210"
          } 
```
<br/>


### STEP-2: Login User

```bash
   POST:  localhost:8080/login
   Body:  {
            "username": "sumit@example.com",
            "password": "password123"
          }
```

**Response:**
```bash
    {
      "token": "<JWT_TOKEN>",
      "username": "sumit@example.com"
    }
```
Save this token in Angular FE to use in the `Authorization` header for subsequent requests.

<br/>


### STEP-3: Create Accounts for Logged-in User (MySQL)
Since we have not created the backend API to open the accounts, we are creating them manually for testing-
```sql
INSERT INTO accounts (customer_id, account_number, account_type, branch_address, created_at) VALUES (1, 1865764534, 'Savings', '123 Main Street, New York', CURDATE());
INSERT INTO accounts (customer_id, account_number, account_type, branch_address, created_at) VALUES (1, 2365764008, 'Chequing', '25 Mathews Blvd, Toronto', CURDATE());
```

<br/>

### STEP-4: Fetch Logged-in User Accounts
- JWT token is sent in the `Authorization` header.
- `JwtTokenValidationFilter` always intercept the request and validates this token and sets the Authentication object (containing the user details and authorities) in the **SecurityContext**.
- Only authorized users with required authorities can access this endpoint.

```bash
    GET:  http://localhost:8080/account
    Headers:
        Authorization: Bearer <JWT_TOKEN>
```


<br/>


### STEP-5: Submit Contact Us Form (public endpoint)
No JWT required as this endpoint is public (`permitAll()`).
```bash
   POST:  localhost:8080/contactus
   Body:  {
            "contactName": "Test",
            "contactEmail": "test@gmail.com",
            "subject": "private coaching",
            "message": "Need to enquire about private tution"
          }
```

---
<br/>




## 🔄 Login Request Flow (End-to-End)


### STEP-1: Client sends Login Request
Angular (or any frontend) sends a POST request to /login with JSON payload:<br/>
(GET /login is blocked, only POST is allowed.)
```bash
   POST:  localhost:8080/login
   Body:  {
            "username": "sumit@example.com",
            "password": "password123"
          }
```

---


### STEP-2: Request enters Spring Security Filter Chain

&nbsp;&nbsp;&nbsp;&nbsp; ✔ <b>CORS : </b> Origin validated (http://localhost:4200) <br/><br/>
&nbsp;&nbsp;&nbsp;&nbsp; ✔ <b>CSRF : </b> Disabled for JWT stateless endpoints. JWT is not vulnerable to CSRF attack because the browser automatically does NOT send the JWT with requests. And CSRF relies on automatic credential sending by the browser.<br/><br/>
&nbsp;&nbsp;&nbsp;&nbsp; ✔ <b>Access Rule Evaluation :</b> Check if use is allowed to access this URL <br/>
&nbsp;&nbsp;&nbsp;&nbsp; &nbsp;&nbsp;&nbsp;&nbsp; &nbsp;&nbsp;&nbsp;&nbsp; &nbsp;&nbsp;&nbsp;&nbsp; &nbsp;&nbsp;&nbsp;&nbsp; &nbsp;&nbsp;&nbsp;&nbsp; &nbsp;&nbsp;&nbsp;&nbsp; &nbsp;&nbsp;&nbsp;&nbsp; &nbsp;&nbsp;&nbsp;&nbsp; &nbsp; &nbsp;&nbsp;&nbsp;&nbsp; .requestMatchers(HttpMethod.POST, "/login").permitAll() <br/>
&nbsp;&nbsp;&nbsp;&nbsp; &nbsp;&nbsp;&nbsp;&nbsp; &nbsp;&nbsp;&nbsp;&nbsp; &nbsp;&nbsp;&nbsp;&nbsp; &nbsp;&nbsp;&nbsp;&nbsp; &nbsp;&nbsp;&nbsp;&nbsp; &nbsp;&nbsp;&nbsp;&nbsp; &nbsp;&nbsp;&nbsp;&nbsp; &nbsp;&nbsp;&nbsp;&nbsp; &nbsp; &nbsp;&nbsp;&nbsp;&nbsp; <b>Spring Security is only answering:</b> Do I need a logged-in user to access /login? <br/>
&nbsp;&nbsp;&nbsp;&nbsp; &nbsp;&nbsp;&nbsp;&nbsp; &nbsp;&nbsp;&nbsp;&nbsp; &nbsp;&nbsp;&nbsp;&nbsp; &nbsp;&nbsp;&nbsp;&nbsp; &nbsp;&nbsp;&nbsp;&nbsp; &nbsp;&nbsp;&nbsp;&nbsp; &nbsp;&nbsp;&nbsp;&nbsp; &nbsp;&nbsp;&nbsp;&nbsp; &nbsp; &nbsp;&nbsp;&nbsp;&nbsp; Answer: ❌ No → permitAll() <br/>

---


### STEP-3: LoginController receives request
<br/>

#### STEP-3.1: We trigger the <span style="color: red; font-weight: bold;">AUTHENTICATION</span> by invoking AuthenticationManager
```bash
   Authentication authentication = authenticationManager.authenticate( new UsernamePasswordAuthenticationToken( dto.getUsername(), dto.getPassword()) );
```

&nbsp;&nbsp;&nbsp;&nbsp; **Authentication Manager internal flow :**
```
    AuthenticationManager
               ↓
    DaoAuthenticationProvider
               ↓
    1. CustomUserDetailsService -> loadUserByUsername("sumit@example.com")
       It fetches user from DB -
       ✔  If found     → Authorities are mapped and return Spring Security User object from loadUserByUsername() and request goes back to DaoAuthenticationProvider
       ❌ If not found → UsernameNotFoundException → 401
    2. PasswordEncoder
       It matches the raw password from UI and encoded password from DB -
       ✔  If matches → authentication SUCCESS and Authentication object is created
       ❌ If not → BadCredentialsException → 401
```
<br/>

#### STEP-3.2: Create JWT token and return the token to user
Fetch Customer from DB by username and create JWT token.
```java
   UserDetails userDetails = customUserDetailsService.loadUserByUsername(dto.getUsername());
   String token = jwtUtils.generateToken(userDetails);
```

- Token contains:
    - `sub`         → username/email       (identifies the user, ex: "sumit@example.com")
    - `authorities` → roles/permissions    (permissions for that user, ex: ["VIEWACCOUNT", "VIEWBALANCE"])
    - `iat`         → issued timestamp     (issued timestamp, ex: 1700000000)
    - `exp`         → expiration timestamp (expiry timestamp, ex: 1700000000)
- Returned to client in response body
<br/>

---
<br/>

## 🔐 Subsequent Secured Requests


### STEP-1: Angular/Postman tries to access Secure APIs
Client sends JWT Token in the `Authorization` header
```bash
  GET: /account
  Headers:
      Authorization: Bearer <JWT_TOKEN>
```

<br/>

### STEP-2: `JwtTokenValidationFilter` intercepts the request
- Reads JWT Token from Authorization header → validates token signature and expiration
- Sets Authentication object into **Security Context**
- Perform <span style="color: red; font-weight: bold;">AUTHORIZATION</span> - .hasAuthority("VIEWACCOUNT") <br/>
  &nbsp;&nbsp;&nbsp;&nbsp;      ✔ If Authorized → Executes the endpoint     <br/>
  &nbsp;&nbsp;&nbsp;&nbsp;     ❌ If Not Authorized  → 403 Forbidden        <br/>

**Now with below code we can get the logged-in user in any secured service -**
```text
    Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
    String loggedInUserEmail = authentication.getName();
```

---

<br/>

## 🖼 JWT Request Flow Diagram

When Login - 
```text
Client (Angular/Postman)
        |
        | POST /login (username + password)
        v
LoginController
        |
        |-- AuthenticationManager.authenticate()
        |       |
        |       |-- DaoAuthenticationProvider
        |               |
        |               |-- CustomUserDetailsService.loadUserByUsername()
        |               |-- PasswordEncoder matches password
        |
        |-- JwtUtils.generateToken() -> returns JWT
        |
        v
Response: { "token": "<JWT>", "username": "..." }
```

<br/>


When accessing secure end point -
```text
Client (Angular/Postman)
        |
        | Authorization: Bearer <JWT> for future requests
        v
JwtTokenValidationFilter
        |
        |-- Validate token signature & expiry
        |-- Sets the Authentication object (containing user details and authorities) in the SecurityContext
        v
Secured Controller Endpoint
        |
        |-- Check authorities (.hasAuthority())
        v
Return Response
```



---
<br/>


## 🆚 Session vs JWT

| Comparison     | Session Based Authentication (JSESSIONID) | JWT Authentication    |
|-----------------|-------------------------------------------|-----------------------|
| SecurityContext | Stored in session                         | Rebuilt every request |
| Cookie   Header | JSESSIONID cookie                         | Authorization header  |
| CSRF Protection | Required                                  | Not required          |
| Server State    | Stateful                                  | Stateless             |
| Scalability     | Limited (server stores session)           | High (no server state)|

---
<br/>


## ✅ Summary
- Uses **JWT token-based authentication** (stateless)
- Suitable for **Angular + Spring Boot REST APIs**
- Demonstrates **manual login flow**, **authorization with authorities**, and **token validation**
- Easily extendable to include additional claims or roles in the token