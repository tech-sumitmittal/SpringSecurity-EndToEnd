# Spring Security Social Login with Google / Facebook / Google

This project demonstrates how to secure a Spring Boot application using **form login (username & password)** and **social login**.

---

<br/>

## Authentication vs Authorization

### Social Login (Authentication Only)
Social login providers (Google, Facebook, GitHub) provide **Authentication only**, not **Authorization**. <br/>
Social login providers verify *who the user is*, but they **do not manage roles and permissions**. <br/><br/>

### Authorization Server Options
For advanced authentication + authorization (roles, permissions, policies), you must use a dedicated **Authorization Server**.  <br/><br/>
To implement our own Auth Server -
1. Implement <span style="color: red; font-weight: bold;">Keycloak / Okta</span> as Auth server
2. create our own Auth server using <span style="color: red; font-weight: bold;">Spring Auth Server</span>

---

<br/>

## GitHub OAuth App Configuration

To enable GitHub login, you must create an OAuth App in GitHub.

1. Go to Github developers and create an OAuth App with the following values
   GitHub → Settings → Developer settings → OAuth Apps
   
    ```
    Application Name            : SumitBankApp
    Homepage URL                : http://localhost:8080
    Authorization Callback URL  : http://localhost:8080/login/oauth2/code/github
    ```

   > ⚠️ The callback URL must match **exactly** (protocol, port, path).

2. Copy the generated :
    - **Client ID**
    - **Client Secret**

---

<br/>

## Configure Client ID and Client Secret

You can configure GitHub login using **either Java configuration or application properties**.

### Option 1: Java Configuration

```java
    @Bean
    public ClientRegistrationRepository clientRegistrationRepository() {
        ClientRegistration github = githubClientRegistration();
        return new InMemoryClientRegistrationRepository(github);
    }
    
    private ClientRegistration githubClientRegistration() {
        return CommonOAuth2Provider.GITHUB.getBuilder("github")
                .clientId("YOUR_CLIENT_ID")
                .clientSecret("YOUR_CLIENT_SECRET")
                .build();
    }
```

<br/><br/>

### Option 2: application.properties (Recommended)

```properties
    spring.security.oauth2.client.registration.github.client-id=YOUR_CLIENT_ID
    spring.security.oauth2.client.registration.github.client-secret=YOUR_CLIENT_SECRET
```

✅ **Do NOT manually configure `redirect-uri` unless required**  
Spring Security automatically generates the correct redirect URI.

---

<br/>

## Accessing the Application

Access the application's secure end point in your browser:

```
http://localhost:8080/mysecureapi
```

### Option 1: Form Login

```
Username: sumit
Password: 12345
```

### Option 2: Social Login (GitHub)

- Click **Login with GitHub**
- Authenticate using your GitHub account
- GitHub acts as the **Authentication Provider**

---

<br/>

## Summary

- GitHub OAuth provides **authentication only**
- Authorization requires a separate **Authorization Server**
- Redirect URI must exactly match GitHub configuration
- Static HTML or REST APIs can be protected using Spring Security

---

<br/>

## Future Enhancements

- Add Google and Facebook login
- Integrate Keycloak or Okta for authorization
- Assign roles and permissions after authentication
