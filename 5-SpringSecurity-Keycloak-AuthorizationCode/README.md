# <span style="color: green">Spring Security with Keycloak (Authorization Code Flow)</span>

This project demonstrates how to secure a **Spring Boot REST API** using **Keycloak as an Authorization Server** with the **OAuth 2.0 Authorization Code flow**.

It is designed for **user-based authentication and authorization**, where an **end user logs in via Keycloak**, and the client application obtains a **JWT access token** to call protected APIs.

---

<br/>

## <span style="color: green">Authentication vs Authorization</span>

### Authorization Code Flow (Authentication + Authorization)


In the **Authorization Code flow**, an **end user is always involved**.

Flow overview:
1. A **client application** redirects the user to **Keycloak Login**
2. User authenticates with **username/password**
3. Keycloak redirects back with an **authorization code**
4. Client exchanges the code for:
    - Access Token (JWT)
    - (Optional) Refresh Token
5. Client calls secured APIs using the access token

Keycloak performs:
- **Authentication** → verifies user identity
- **Authorization** → embeds roles/permissions into JWT claims

---

<br/>

## <span style="color: green">Why Keycloak?</span>

Keycloak acts as a **central Authorization Server** and provides:

- OAuth 2.0 / OpenID Connect support
- JWT token issuance
- Role & permission management
- User management & federation
- Token validation via JWKS endpoint

Compared to social login providers:
- Social login → authentication only
- Keycloak → authentication **and** authorization


---

<br/>

## <span style="color: green">Architecture Overview</span>

```

┌────────────┐       UN + PWD        ┌──────────────┐
│            │ ────────────────────> │              │
│            │ <──────────────────── │              │
│ Client App │      Auth Code        │  Auth Server │
│ (Postman)  │                       │  (Keycloak)  │
│            │     CC + Auth Code    │              │
│            │ ────────────────────> │              │
│            │ <──────────────────── │              │
└────────────┘       AT(JWT)         └──────────────┘
      │           
      │ AT(JWT)
      │
      ▼
┌───────────────────┐
│  Resource Server  │
│ (Spring Boot API) │
└───────────────────┘


CC means client credentials (clientId and clientSecret)
AT means Access Token which is in JWT format (as it contains authorities as well)
```

1. Client redirects user to Keycloak login
2. User authenticates
3. Keycloak returns authorization code
4. Client exchanges code for JWT access token
5. Client calls API with `Authorization: Bearer <token>`
6. Spring Boot validates JWT and enforces roles

---

<br/>

## <span style="color: green">Keycloak Configuration</span>

### 1. Start Keycloak Server
```
docker run -p 127.0.0.1:7080:8080 -e KC_BOOTSTRAP_ADMIN_USERNAME=admin -e KC_BOOTSTRAP_ADMIN_PASSWORD=admin quay.io/keycloak/keycloak:26.4.7 start-dev
```

Access Keycloak Admin Console:
```
http://localhost:7080
Username: admin
Password: admin
```

<br/>

### 2. Create a Realm in keycloak
```
Realm Name: sumitbankdev
```

<br/>

### 3. Create a Client (Authorization Code Flow)
```
Client ID              : sumitbank-callcenter-ac
Client Authentication  : Enabled
Authentication flow    : Standard flow (Authorization Code)
Valid redirect URIs    : *
```

<br/>


### 4. Create Users

- In real application we do not create users manually . we use keycloak rest APIs to register users in keycloak.

```
Details -
    Email verified        : enable
    Username              : happy.porwal@gmail.com
    Email                 : happy.porwal@gmail.com
    First Name            : Happy
    Last Name             : Porwal

Credentials - 
    set password          : 12345
```

<br/>

### 5. Create Realm Roles and assign it to the user
Realm roles -> Create role
```
USER
ADMIN
ACCOUNTS
CARDS
LOANS
```

User  →  happy.porwal@gmail.com  →  Role mapping  →  Assign role  →  Realm roles <br/>
Assign: USER (and others as needed)

---

<br/>


## <span style="color: green">Spring Boot Configuration</span>

CODE remains same as the Client Credential flow code

- Authorization enforced using roles from JWT
- Application only acts as **OAuth2 Resource Server**
- JWT validation using Keycloak **issuer-uri**


---

<br/>

## <span style="color: green">Calling secure API</span>
 
- Requires a valid JWT
- Requires role: `USER`
 

### Step 1: Get Access Token from Keycloak

Auth Type: OAuth 2.0  

![img.png](img.png)
![img_1.png](img_1.png)

Click "Get New Access Token" and it will open browser to authenticate the user - 
<br/>
<br/>
<br/>

![img_2.png](img_2.png)
<br/>

After authentication we will get the Access Token in postman
<br/>
<br/>


### Step 2: Call Secured API

```
GET http://localhost:8080/sindetails
Authorization: Bearer <access_token>
```

---

<br/>


## <span style="color: green">Calling public API</span>
- No authentication required
```
GET http://localhost:8080/contactdetails
```

---

<br/>


## <span style="color: green">Summary</span>

- Uses **Keycloak** as Authorization Server
- Implements **OAuth 2.0 Authorization Code Flow**
- End-user authentication with roles
- Secures APIs using **JWT access tokens**
- Stateless, scalable, production-ready