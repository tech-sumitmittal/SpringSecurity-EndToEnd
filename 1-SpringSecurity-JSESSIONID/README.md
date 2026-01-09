# 🔐 Spring Security with JSESSIONID (Basic Authentication)

This project demonstrates a **Spring Security** implementation using **HTTP Basic Authentication**, **session-based security (`JSESSIONID`)**, and **MySQL** as the persistence layer.

The backend is designed to be consumed by an **Angular frontend** (or any REST client such as Postman).

---
<br/>


## 📦 Tech Stack

- Java 17+
- Spring Boot
- Spring Security
- MySQL 8.4 (Docker)
- Angular / Postman (client)
- Session-based authentication (`JSESSIONID`)

---
<br/>


## 🚀 Getting Started

### STEP-1: Start MySQL using Docker

```bash
   docker run -d -p 3306:3306 --name sumitbankdb -e MYSQL_ROOT_USERNAME=root -e MYSQL_ROOT_PASSWORD=root -e MYSQL_DATABASE=sumitbankdb mysql:8.4
```

---

### STEP-2: Start the Spring Boot application

- Open the project in **IntelliJ IDEA**
- Run the main Spring Boot application
- Application will start on **http://localhost:8080**

---
<br/>


## 🔁 API Usage Flow

### STEP-1: Register a New User

```bash
   POST:    localhost:8080/register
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
   POST:    localhost:8080/login
   Body:  {
            "username": "sumit@example.com",
            "password": "password123"
          }
```
<br/>

### STEP-3: Create Accounts for Logged-in User (MySQL)
Since we have not created the backend API to open the accounts, we are creating them manually for testing-
```sql
INSERT INTO accounts (customer_id, account_number, account_type, branch_address, created_at) VALUES (1, 1865764534, 'Savings', '123 Main Street, New York', CURDATE());
INSERT INTO accounts (customer_id, account_number, account_type, branch_address, created_at) VALUES (1, 2365764008, 'Chequing', '25 Mathews Blvd, Toronto', CURDATE());
```
<br/>

### STEP-4: Fetch Logged-in User Accounts
Here the postman is automatically sending the JSESSIONID in the request.
```bash
   GET:  localhost:8080/account
   Cookie: JSESSIONID=abc123
```
<br/>


### STEP-5: Submit Contact Us Form (No need to be logged in as it does not require Authentication)

```bash
   POST:    localhost:8080/contactus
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
   POST:    localhost:8080/contactus
   Body:  {
            "username": "sumit@example.com",
            "password": "password123"
          }
```

---


### STEP-2: Request enters Spring Security Filter Chain

&nbsp;&nbsp;&nbsp;&nbsp; ✔ <b>CORS : </b> Origin validated (http://localhost:4200) <br/>
&nbsp;&nbsp;&nbsp;&nbsp; ✔ <b>CSRF : </b> /login is excluded for csrf token <br/>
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

#### STEP-3.2: Store authentication object in SecurityContext

&nbsp;&nbsp;&nbsp;&nbsp; Once the Authentication is completed, we store the authentication object in SecurityContext:
```bash
    SecurityContextHolder.getContext().setAuthentication(authentication);
```
&nbsp;&nbsp;&nbsp;&nbsp; Because we configured:
```bash
    .sessionCreationPolicy(SessionCreationPolicy.ALWAYS)
```

&nbsp;&nbsp;&nbsp;&nbsp; ➡ Spring creates an HTTP session<br/>
&nbsp;&nbsp;&nbsp;&nbsp; ➡ Store the Authentication object in this current HTTP session<br/>
&nbsp;&nbsp;&nbsp;&nbsp; ➡ Session ID is returned as a cookie (JSESSIONID)<br/>
<br/>


#### STEP-3.3: Controller continues execution
&nbsp;&nbsp;&nbsp;&nbsp; ➡ Fetches customer details  <br/>
&nbsp;&nbsp;&nbsp;&nbsp; ➡ Returns them to Angular

```bash
   200 OK

   Set-Cookie: JSESSIONID=abc123
   {
      "id": 1,
      "email": "sumit@example.com",
      "authorities": [...]
   }
```

---
<br/>


## 🔐 Subsequent Secured Requests


### STEP-1: Angular/Postman sends
```bash
  GET: /account     (Cookie: JSESSIONID=abc123)
```


### STEP-2: Spring Security
&nbsp;&nbsp;&nbsp;&nbsp; ➡ Reads session via JSESSIONID <br/>
&nbsp;&nbsp;&nbsp;&nbsp; ➡ Restores SecurityContext     <br/>
&nbsp;&nbsp;&nbsp;&nbsp; ➡ Perform <span style="color: red; font-weight: bold;">AUTHORIZATION</span> -    .hasAuthority("VIEWACCOUNT") <br/>
&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;      ✔ If Authorized → 200 OK         <br/>
&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;     ❌ If Not Authorized  → 403 Forbidden                     <br/>
<br/>

**Now with below code we can get the logged-in user in any secured service -**
```text
    Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
    String loggedInUserEmail = authentication.getName();
```





---
<br/>


## 🆚 Session vs JWT

| Comparison      | Session Based Authentication (JSESSIONID) | JWT Authentication    |
|-----------------|-------------------------------------------|-----------------------|
| SecurityContext | Stored in session                         | Rebuilt every request |
| Cookie   Header | JSESSIONID cookie                         | Authorization header  |
| CSRF Protection | Required                                  | Not required          |
| Server State    | Stateful                                  | Stateless             |
| Scalability     | Limited (server stores session)           | High (no server state)|


---
<br/>


## ✅ Summary

- Uses **session-based authentication**
- Suitable for **Angular + Spring Boot**
- Demonstrates **manual login flow**, **CSRF**, and **authorization**
- Easily extendable to **JWT-based authentication**