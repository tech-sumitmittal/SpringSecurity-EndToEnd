# <span style="color: green">Spring Security with Keycloak (Client Credentials Flow)</span>

This project demonstrates how to secure a **Spring Boot REST API** using **Keycloak as an Authorization Server** with the **OAuth2 Client Credentials flow**.

It is designed for **API-to-API (machine-to-machine)** authentication and authorization using **JWT access tokens**.

---

<br/>

## <span style="color: green">Authentication vs Authorization</span>

### Client Credentials Flow (Authentication + Authorization)

In the **Client Credentials flow**, there is **no end user** involved.

- A **client (service / application)** authenticates itself to Keycloak using
    - `client_id`
    - `client_secret`
- Keycloak issues a **JWT access token**
- The client uses this token to call protected APIs

Keycloak performs:
- **Authentication** → validates client credentials
- **Authorization** → embeds roles/permissions into the JWT

---

<br/>

## <span style="color: green">Why Keycloak?</span>

Keycloak acts as a **central Authorization Server** and provides:

- Token issuance (JWT)
- Role and permission management
- Client authentication
- Token validation support (JWKS)

Compared to social login providers:
- Social login → **authentication only**
- Keycloak → **authentication + authorization**

---

<br/>

## <span style="color: green">Architecture Overview</span>

```

┌────────────┐         CC         ┌──────────────┐
│  Postman   │ ─────────────────> │  AuthServer  │
│ (Client)   │ <───────────────── │  (Keycloak)  │
└────────────┘                    └──────────────┘
      │           
      │ Access Token (JWT)
      │
      ▼
┌───────────────────┐
│  Resource Server  │
│ (Spring Boot API) │
└───────────────────┘


CC means client credentials (clientId and clientSecret)
AT means Access Token which is in JWT format (as it contains authorities as well)
```

1. Client authenticates with Keycloak using **client credentials**
2. Keycloak issues a **JWT access token**
3. Client calls API with `Authorization: Bearer <token>`
4. Spring Boot validates token and enforces authorization

---

<br/>

## <span style="color: green">Keycloak Configuration</span>

### 1. Create below command in terminal to start the keycloak server
```
docker run -p 127.0.0.1:7080:8080 -e KC_BOOTSTRAP_ADMIN_USERNAME=admin -e KC_BOOTSTRAP_ADMIN_PASSWORD=admin quay.io/keycloak/keycloak:26.4.7 start-dev

Now we are access keycloak at-   localhost:7080       [admin/admin]
```


### 2. Create a Realm in keycloak
```
Realm Name: sumitbankdev
```


### 3. Create a Client
```
Client ID              : sumitbank-callcenter-cc
Client Authentication  : enable
Authentication flow    : Service accounts roles
```


### 4. Create Realm Roles and assign it to the client
Realm roles -> Create role
```
USER
ADMIN
ACCOUNTS
CARDS
LOANS
```

Clients → sumitbank-callcenter-cc → Service Account Roles -> Realm roles <br/>
Assign: USER (and others as needed)


---





<br/>

## <span style="color: green">Spring Boot Configuration</span>

### 1. application.yml

```yaml
spring:
  security:
    oauth2:
      resourceserver:
        jwt:
          issuer-uri: http://localhost:7080/realms/sumitbankdev
```

Spring Security automatically:
- Discovers Keycloak endpoints
- Fetches JWKS public keys
- Validates JWT signature and issuer


---


### 2. KeycloakRoleConverter.java

> Access Token (extract Roles) → Granted Authorities

<br/>
 
Keycloak roles are stored in JWT Access Token under:

```json
"realm_access": {
  "roles": ["USER", "ACCOUNTS"]
}
```

<br/>

The project includes a custom Jwt converter : **KeycloakRoleConverter**, which Extracts `realm_access.roles` and converts them into Spring authorities
```
USER → ROLE_USER
ACCOUNTS → ROLE_ACCOUNTS
```

Extracts Keycloak roles from JWT token(realm_access.roles) and convert them into spring security desired format (GrantedAuthority)
 - Reads raw JWT claims
 - Extract realm_access.roles
 - Convert ["ACCOUNTS", "CARDS", "LOANS"] → ["ROLE_ACCOUNTS", "ROLE_CARDS", "ROLE_LOANS"]
 - returns Collection<GrantedAuthority>

---

### 3. SecurityConfig.java

- SESSIONLESS (No server-side sessions)
- CSRF disabled (REST API)
- Authorization based on Keycloak roles

Keycloak: Validates JWT access tokens issued by Keycloak and enforces authorization rules

```java
// check authorities
.requestMatchers("/sindetails").hasRole("USER")
    
    
// integrate KeycloakRoleConverter
JwtAuthenticationConverter jwtAuthenticationConverter = new JwtAuthenticationConverter();
jwtAuthenticationConverter.setJwtGrantedAuthoritiesConverter(new KeycloakRoleConverter());
        
.oauth2ResourceServer(rsc -> rsc.jwt(jwtConfigurer ->
jwtConfigurer.jwtAuthenticationConverter(jwtAuthenticationConverter)));
```


---

<br/>

## <span style="color: green">Calling secure API</span>
 
- Requires a valid JWT
- Requires role: `USER`
 
### Step 1: Get Access Token from Keycloak


![img.png](src/main/resources/static/img.png)

<br/>

```
POST http://localhost:7080/realms/sumitbankdev/protocol/openid-connect/token
```

Form parameters:
```
grant_type= client_credentials
client_id= sumitbank-callcenter-cc
client_secret= <client-secret>
scope= openid email profile
```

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
- Implements **Client Credentials flow**
- Secures APIs using **JWT access tokens**
- Stateless, scalable, and production-ready