# Authorization Code Flow vs Authorization Code + PKCE

## 📖 Tổng quan

Tài liệu này giải thích chi tiết về 2 OAuth2 flows phổ biến nhất:
- **Authorization Code Flow** (Classic)
- **Authorization Code Flow + PKCE** (Modern)

---

## 🎯 Mục lục

1. [Authorization Code Flow (Classic)](#1-authorization-code-flow-classic)
2. [Authorization Code Flow + PKCE](#2-authorization-code-flow--pkce)
3. [So sánh chi tiết](#3-so-sánh-chi-tiết)
4. [Code Interception Attack](#4-code-interception-attack)
5. [PKCE hoạt động như thế nào](#5-pkce-hoạt-động-như-thế-nào)
6. [Khi nào dùng flow nào](#6-khi-nào-dùng-flow-nào)
7. [Code Examples](#7-code-examples)
8. [Best Practices](#8-best-practices)

---

## 1. Authorization Code Flow (Classic)

### 📝 Định nghĩa

**Authorization Code Flow** là OAuth2 grant type được định nghĩa trong RFC 6749 (2012), dùng để:
- Web applications có backend server
- Client có khả năng bảo mật `client_secret`

### 🔄 Flow Diagram

```
┌─────────────┐                              ┌─────────────┐
│   Client    │                              │   Server    │
│   (App)     │                              │ (Keycloak)  │
└──────┬──────┘                              └──────┬──────┘
       │                                            │
       │ 1. Authorization Request                   │
       │    GET /authorize?                         │
       │      client_id=web-app&                    │
       │      redirect_uri=https://app.com/callback&│
       │      response_type=code&                   │
       │      scope=openid email profile            │
       ├───────────────────────────────────────────>│
       │                                            │
       │<───────────────────────────────────────────┤
       │    2. Login Page                           │
       │                                            │
       │ 3. User Authentication                     │
       │    (Username + Password)                   │
       ├───────────────────────────────────────────>│
       │                                            │
       │                                      Verify credentials
       │                                            │
       │<───────────────────────────────────────────┤
       │    4. Authorization Code                   │
       │    302 Redirect                            │
       │    https://app.com/callback?code=ABC123    │
       │                                            │
       │ 5. Token Request                           │
       │    POST /token                             │
       │      grant_type=authorization_code&        │
       │      code=ABC123&                          │
       │      client_id=web-app&                    │
       │      client_secret=SECRET123&              │
       │      redirect_uri=https://app.com/callback │
       ├───────────────────────────────────────────>│
       │                                            │
       │                                      Verify:
       │                                      - code valid?
       │                                      - client_secret correct?
       │                                      - redirect_uri match?
       │                                            │
       │<───────────────────────────────────────────┤
       │    6. Access Token                         │
       │    {                                       │
       │      "access_token": "eyJhbGc...",         │
       │      "token_type": "Bearer",               │
       │      "expires_in": 3600,                   │
       │      "refresh_token": "eyJhbGc...",        │
       │      "scope": "openid email profile"       │
       │    }                                       │
```

### 🔑 Request Parameters

#### Authorization Request (Step 1):
```http
GET /realms/authentication-service/protocol/openid-connect/auth?
  response_type=code&
  client_id=web-app&
  redirect_uri=https://app.com/callback&
  scope=openid email profile&
  state=random_state_string
```

| Parameter | Required | Description |
|-----------|----------|-------------|
| `response_type` | ✅ Yes | `code` - Yêu cầu authorization code |
| `client_id` | ✅ Yes | Client ID đăng ký trong Keycloak |
| `redirect_uri` | ✅ Yes | URL callback sau khi login |
| `scope` | ✅ Yes | Quyền yêu cầu: `openid email profile` |
| `state` | ⚠️ Recommended | Random string chống CSRF |

#### Token Request (Step 5):
```http
POST /realms/authentication-service/protocol/openid-connect/token
Content-Type: application/x-www-form-urlencoded

grant_type=authorization_code&
code=ABC123&
client_id=web-app&
client_secret=SECRET123&
redirect_uri=https://app.com/callback
```

| Parameter | Required | Description |
|-----------|----------|-------------|
| `grant_type` | ✅ Yes | `authorization_code` |
| `code` | ✅ Yes | Authorization code nhận được |
| `client_id` | ✅ Yes | Client ID |
| `client_secret` | ✅ Yes | Client Secret (Confidential client) |
| `redirect_uri` | ✅ Yes | Phải khớp với request ban đầu |

### ✅ Ưu điểm

- ✅ **An toàn cho Confidential clients**: Client secret được bảo vệ trên server
- ✅ **Separation of concerns**: User credentials không bao giờ đến client app
- ✅ **Widely supported**: Tất cả OAuth2 providers đều support
- ✅ **Refresh token**: Có thể lấy token mới mà không cần login lại

### ❌ Nhược điểm

- ❌ **Cần client_secret**: Không phù hợp Public clients (SPA, Mobile)
- ❌ **Secret exposure risk**: Secret có thể bị lộ trong mobile/desktop apps
- ❌ **Code interception**: Public clients dễ bị tấn công code interception
- ❌ **Không phù hợp SPA**: Browser không thể giữ secret an toàn

### 🎯 Use Cases

| Use Case | Suitable? | Reason |
|----------|-----------|--------|
| **Server-side Web App** (PHP, Java) | ✅ YES | Có backend bảo vệ secret |
| **Single Page App** (React, Vue) | ❌ NO | Secret bị lộ trong browser |
| **Mobile App** (iOS, Android) | ❌ NO | Secret bị decompile |
| **Desktop App** | ❌ NO | Secret trong binary |
| **Microservices** (M2M) | ⚠️ Use Client Credentials | Không phải user flow |

---

## 2. Authorization Code Flow + PKCE

### 📝 Định nghĩa

**PKCE** (Proof Key for Code Exchange - RFC 7636, 2015) là extension của Authorization Code Flow:
- **KHÔNG cần client_secret**
- Chống code interception attack
- Dành cho Public clients (SPA, Mobile apps)

### 🔄 Flow Diagram

```
┌─────────────┐                              ┌─────────────┐
│   Client    │                              │   Server    │
│   (SPA)     │                              │ (Keycloak)  │
└──────┬──────┘                              └──────┬──────┘
       │                                            │
       │ 1. Generate PKCE                           │
       │    code_verifier = random(43-128 chars)    │
       │    code_challenge = SHA256(verifier)       │
       │    code_challenge_method = "S256"          │
       │                                            │
       │ 2. Authorization Request                   │
       │    GET /authorize?                         │
       │      client_id=web-app&                    │
       │      redirect_uri=https://app.com/callback&│
       │      response_type=code&                   │
       │      code_challenge=HASH_OF_VERIFIER&      │
       │      code_challenge_method=S256            │
       ├───────────────────────────────────────────>│
       │                                            │
       │<───────────────────────────────────────────┤
       │    3. Login Page                           │
       │                                            │
       │ 4. User Authentication                     │
       ├───────────────────────────────────────────>│
       │                                            │
       │                              Store code_challenge
       │                              with authorization code
       │                                            │
       │<───────────────────────────────────────────┤
       │    5. Authorization Code                   │
       │    302 Redirect                            │
       │    https://app.com/callback?code=ABC123    │
       │                                            │
       │ 6. Token Request                           │
       │    POST /token                             │
       │      grant_type=authorization_code&        │
       │      code=ABC123&                          │
       │      client_id=web-app&                    │
       │      code_verifier=ORIGINAL_VERIFIER&      │
       │      redirect_uri=https://app.com/callback │
       │    (NO client_secret!)                     │
       ├───────────────────────────────────────────>│
       │                                            │
       │                              Verify:
       │                              SHA256(code_verifier) 
       │                              == code_challenge?
       │                                            │
       │<───────────────────────────────────────────┤
       │    7. Access Token                         │
       │    { access_token, refresh_token, ... }    │
```

### 🔑 Request Parameters

#### Authorization Request (Step 2):
```http
GET /realms/authentication-service/protocol/openid-connect/auth?
  response_type=code&
  client_id=web-app&
  redirect_uri=https://app.com/callback&
  scope=openid email profile&
  state=random_state&
  code_challenge=E9Melhoa2OwvFrEMTJguCHaoeK1t8URWbuGJSstw-cM&
  code_challenge_method=S256
```

| Parameter | Required | Description |
|-----------|----------|-------------|
| `code_challenge` | ✅ Yes | SHA256 hash của `code_verifier` |
| `code_challenge_method` | ✅ Yes | `S256` (SHA256) hoặc `plain` |

#### Token Request (Step 6):
```http
POST /realms/authentication-service/protocol/openid-connect/token
Content-Type: application/x-www-form-urlencoded

grant_type=authorization_code&
code=ABC123&
client_id=web-app&
code_verifier=dBjftJeZ4CVP-mB92K27uhbUJU1p1r_wW1gFWFOEjXk&
redirect_uri=https://app.com/callback
```

| Parameter | Required | Description |
|-----------|----------|-------------|
| `code_verifier` | ✅ Yes | Giá trị random ban đầu |
| `client_secret` | ❌ NO | **KHÔNG CẦN** với PKCE! |

### ✅ Ưu điểm

- ✅ **Không cần client_secret**: An toàn cho Public clients
- ✅ **Chống code interception**: Code bị đánh cắp không dùng được
- ✅ **Modern standard**: OAuth2.1 khuyến nghị dùng cho ALL clients
- ✅ **Phù hợp SPA/Mobile**: Không lo secret bị lộ
- ✅ **Dynamic protection**: Mỗi request dùng verifier khác nhau

### ❌ Nhược điểm

- ⚠️ **Phức tạp hơn**: Phải generate verifier và challenge
- ⚠️ **Legacy không support**: Một số OAuth2 servers cũ chưa hỗ trợ
- ⚠️ **Client-side logic**: Client phải tự implement PKCE (nhưng lib đã handle)

### 🎯 Use Cases

| Use Case | Suitable? | Reason |
|----------|-----------|--------|
| **Single Page App** (React, Vue, Next.js) | ✅ **YES** | Không cần secret, an toàn |
| **Mobile App** (iOS, Android) | ✅ **YES** | Chống code interception |
| **Desktop App** | ✅ **YES** | Không lo secret trong binary |
| **Server-side App** | ✅ **YES** | OAuth2.1 khuyến nghị cho ALL |
| **IoT Devices** | ✅ **YES** | Không lưu được secret |

---

## 3. So sánh Chi tiết

### 📊 Comparison Table

| Feature | **Authorization Code** | **Authorization Code + PKCE** |
|---------|------------------------|-------------------------------|
| **RFC** | RFC 6749 (2012) | RFC 7636 (2015) |
| **Client Secret** | ✅ Required | ❌ Optional/Not needed |
| **Code Verifier** | ❌ No | ✅ Yes (random string) |
| **Code Challenge** | ❌ No | ✅ Yes (SHA256 hash) |
| **Security Level** | 🟡 Good (Confidential)<br>🔴 Poor (Public) | 🟢 Excellent |
| **Public Clients** | ❌ Unsafe | ✅ Safe |
| **Confidential Clients** | ✅ Traditional | ✅ Better (OAuth2.1) |
| **Code Interception** | ⚠️ Vulnerable (Public) | ✅ Protected |
| **SPA/Mobile** | ❌ Not recommended | ✅ **Recommended** |
| **Complexity** | Simple | +PKCE generation |
| **Library Support** | All | Most modern (NextAuth, Auth0, etc.) |
| **OAuth2.1 Status** | ⚠️ Legacy | ✅ **Required** |

### 🔒 Security Comparison

#### Scenario: Code Interception Attack

**Classic Authorization Code (Public client):**
```
1. Hacker intercepts: code=ABC123
2. Hacker sends: 
   POST /token
     code=ABC123
     client_id=web-app
     (no secret needed for Public client)
3. ❌ Keycloak returns token to HACKER!
```

**Authorization Code + PKCE:**
```
1. Hacker intercepts: code=ABC123
2. Hacker sends:
   POST /token
     code=ABC123
     client_id=web-app
     code_verifier=??? (KHÔNG CÓ!)
3. ✅ Keycloak REJECTS (verifier doesn't match challenge)

4. Legitimate client sends:
   POST /token
     code=ABC123
     code_verifier=ORIGINAL_VERIFIER
5. ✅ Keycloak verifies SHA256(verifier) == challenge
6. ✅ Returns token to LEGITIMATE CLIENT
```

---

## 4. Code Interception Attack

### 🚨 Attack Scenario

#### **Tình huống:**
User đang dùng app trên public WiFi hoặc bị malware.

#### **Flow bị tấn công (Classic - Public client):**

```
┌──────┐    ┌─────────┐    ┌─────────┐    ┌──────────┐
│ User │───>│  App    │───>│ Keycloak│───>│ Redirect │
└──────┘    └─────────┘    └─────────┘    └────┬─────┘
                                                │
                 ⚠️ HACKER INTERCEPTS           │
                 http://app.com/callback?code=ABC123
                                                │
                            ┌───────────────────┘
                            ▼
                     ┌──────────┐
                     │  Hacker  │
                     └────┬─────┘
                          │
                          │ POST /token
                          │   code=ABC123
                          │   client_id=web-app
                          │   (Public - no secret needed!)
                          ▼
                     ┌──────────┐
                     │ Keycloak │
                     └────┬─────┘
                          │
                          ▼
                    ❌ Token leaked to HACKER!
```

### ✅ PKCE Protection

```
┌──────┐    ┌─────────┐    ┌─────────┐
│ User │───>│  App    │───>│ Keycloak│
└──────┘    └────┬────┘    └────┬────┘
                 │              │
           Generate verifier    │
           Store locally        │
                 │              │
           Send challenge  ────>│
                                │ Store challenge
                                │
                 ⚠️ HACKER INTERCEPTS CODE
                 (but NOT verifier!)
                                │
                  Hacker tries: │
                  POST /token   │
                    code=ABC    │
                    verifier=???│
                                ▼
                          ❌ REJECTED!
                          (wrong verifier)
                                
                  App sends:
                  POST /token
                    code=ABC
                    verifier=ORIGINAL
                                ▼
                          ✅ VERIFIED!
                          (SHA256 match)
                                │
                                ▼
                          ✅ Token to APP
```

**Tại sao an toàn?**
- Hacker chỉ có `code` (từ redirect URL)
- Hacker KHÔNG có `code_verifier` (chỉ app có)
- Keycloak verify: `SHA256(verifier) == challenge`
- Không đúng → Reject!

---

## 5. PKCE hoạt động như thế nào

### 🔐 PKCE Components

| Component | Description | Example |
|-----------|-------------|---------|
| **code_verifier** | Random string (43-128 ký tự) | `dBjftJeZ4CVP-mB92K27uhbUJU1p1r_wW1gFWFOEjXk` |
| **code_challenge** | SHA256 hash của verifier | `E9Melhoa2OwvFrEMTJguCHaoeK1t8URWbuGJSstw-cM` |
| **code_challenge_method** | Hashing method | `S256` (SHA256) hoặc `plain` |

### 📝 Step-by-Step

#### **Step 1: Generate Code Verifier**

```javascript
// JavaScript example
function generateCodeVerifier() {
  const array = new Uint8Array(32);
  crypto.getRandomValues(array);
  return base64URLEncode(array);
}

// Result: "dBjftJeZ4CVP-mB92K27uhbUJU1p1r_wW1gFWFOEjXk"
```

**Requirements:**
- Length: 43-128 characters
- Characters: `[A-Z]`, `[a-z]`, `[0-9]`, `-`, `.`, `_`, `~`
- High entropy (cryptographically random)

#### **Step 2: Generate Code Challenge**

```javascript
function generateCodeChallenge(verifier) {
  const encoder = new TextEncoder();
  const data = encoder.encode(verifier);
  return crypto.subtle.digest('SHA-256', data)
    .then(hash => base64URLEncode(hash));
}

// Input:  "dBjftJeZ4CVP-mB92K27uhbUJU1p1r_wW1gFWFOEjXk"
// Output: "E9Melhoa2OwvFrEMTJguCHaoeK1t8URWbuGJSstw-cM"
```

**Methods:**
- `S256`: SHA-256 hash (khuyến nghị)
- `plain`: Không hash (chỉ dùng khi không support SHA-256)

#### **Step 3: Store Verifier**

```javascript
// Lưu verifier để dùng sau
sessionStorage.setItem('code_verifier', verifier);
// hoặc
localStorage.setItem('pkce_verifier', verifier);
// hoặc (React/Next.js)
const [verifier, setVerifier] = useState(generatedVerifier);
```

#### **Step 4: Send Challenge to Server**

```http
GET /authorize?
  response_type=code&
  client_id=web-app&
  redirect_uri=https://app.com/callback&
  code_challenge=E9Melhoa2OwvFrEMTJguCHaoeK1t8URWbuGJSstw-cM&
  code_challenge_method=S256
```

Server (Keycloak) lưu `code_challenge` với `authorization_code`.

#### **Step 5: Receive Code**

```http
HTTP/1.1 302 Found
Location: https://app.com/callback?code=ABC123&state=xyz
```

#### **Step 6: Exchange Code with Verifier**

```http
POST /token
Content-Type: application/x-www-form-urlencoded

grant_type=authorization_code&
code=ABC123&
client_id=web-app&
redirect_uri=https://app.com/callback&
code_verifier=dBjftJeZ4CVP-mB92K27uhbUJU1p1r_wW1gFWFOEjXk
```

#### **Step 7: Server Verification**

```python
# Server-side (Keycloak)
def verify_pkce(code_verifier, stored_challenge, method):
    if method == "S256":
        calculated_challenge = sha256(code_verifier).base64url()
    elif method == "plain":
        calculated_challenge = code_verifier
    
    if calculated_challenge == stored_challenge:
        return True  # ✅ Valid
    else:
        return False  # ❌ Invalid
```

---

## 6. Khi nào dùng Flow nào

### 🎯 Decision Tree

```
Bạn đang build app gì?
    │
    ├─> Server-side Web App (PHP, Java traditional)
    │   └─> ✅ Authorization Code (Classic)
    │       hoặc ✅ Authorization Code + PKCE (OAuth2.1)
    │
    ├─> Single Page App (React, Vue, Next.js)
    │   └─> ✅ Authorization Code + PKCE (REQUIRED!)
    │
    ├─> Mobile App (iOS, Android)
    │   └─> ✅ Authorization Code + PKCE (REQUIRED!)
    │
    ├─> Desktop App
    │   └─> ✅ Authorization Code + PKCE
    │
    ├─> Backend Service (M2M)
    │   └─> ✅ Client Credentials Flow (không phải user flow)
    │
    └─> IoT Device
        └─> ✅ Device Authorization Flow
            hoặc ✅ Authorization Code + PKCE
```

### 📋 Recommendations by Client Type

| Client Type | Recommended Flow | Client Secret? | PKCE? |
|-------------|-----------------|----------------|-------|
| **Server-side Web** | Authorization Code | ✅ Yes | ⚠️ Optional (but recommended) |
| **Single Page App** | Authorization Code | ❌ No | ✅ **Required** |
| **Mobile App** | Authorization Code | ❌ No | ✅ **Required** |
| **Desktop App** | Authorization Code | ❌ No | ✅ **Required** |
| **Backend Service** | Client Credentials | ✅ Yes | ❌ N/A |
| **IoT Device** | Device Flow / Auth Code | ❌ No | ✅ Yes |

### 🌍 OAuth2.1 Recommendations

> **OAuth 2.1** (Draft): "Authorization Code Flow with PKCE is **REQUIRED** for all OAuth clients, including confidential clients."

**Nghĩa là:**
- ✅ LUÔN dùng PKCE (kể cả khi có client_secret)
- ❌ Classic Authorization Code → Deprecated
- ✅ PKCE provides additional security layer

---

## 7. Code Examples

### 🔵 Example 1: Next.js (NextAuth.js) - PKCE

```typescript
// pages/api/auth/[...nextauth].ts
import NextAuth from "next-auth";
import KeycloakProvider from "next-auth/providers/keycloak";

export default NextAuth({
  providers: [
    KeycloakProvider({
      clientId: process.env.KEYCLOAK_CLIENT_ID!,      // "web-app"
      clientSecret: process.env.KEYCLOAK_CLIENT_SECRET!, // "" (empty for Public)
      issuer: process.env.KEYCLOAK_ISSUER!,           // "http://localhost:8765/realms/..."
      
      // ✅ NextAuth TỰ ĐỘNG dùng PKCE!
      // Không cần config thêm gì
    })
  ],
  
  callbacks: {
    async jwt({ token, account }) {
      // Lưu access_token vào JWT
      if (account) {
        token.accessToken = account.access_token;
        token.refreshToken = account.refresh_token;
        token.idToken = account.id_token;
      }
      return token;
    },
    
    async session({ session, token }) {
      // Expose token ra session
      session.accessToken = token.accessToken;
      session.idToken = token.idToken;
      return session;
    }
  },
  
  events: {
    async signOut({ token }) {
      // Logout khỏi Keycloak
      if (token.idToken) {
        const logoutUrl = new URL(
          `${process.env.KEYCLOAK_ISSUER}/protocol/openid-connect/logout`
        );
        logoutUrl.searchParams.set("id_token_hint", token.idToken);
        await fetch(logoutUrl);
      }
    }
  }
});
```

```typescript
// pages/login.tsx
import { signIn, signOut, useSession } from "next-auth/react";

export default function LoginPage() {
  const { data: session } = useSession();

  if (session) {
    return (
      <div>
        <p>Logged in as {session.user?.email}</p>
        <button onClick={() => signOut()}>Logout</button>
      </div>
    );
  }

  return (
    <div>
      <button onClick={() => signIn("keycloak")}>
        Login with Keycloak
      </button>
    </div>
  );
}
```

**Flow tự động:**
1. User click "Login with Keycloak"
2. NextAuth redirect → Keycloak (với PKCE challenge)
3. User login trên Keycloak
4. Keycloak redirect về → `/api/auth/callback/keycloak?code=...`
5. NextAuth exchange code + verifier → tokens
6. NextAuth lưu tokens vào session

### 🟢 Example 2: React SPA (Manual PKCE)

```typescript
// utils/pkce.ts
import crypto from 'crypto';

export function generateCodeVerifier(): string {
  return base64URLEncode(crypto.randomBytes(32));
}

export function generateCodeChallenge(verifier: string): string {
  return base64URLEncode(
    crypto.createHash('sha256').update(verifier).digest()
  );
}

function base64URLEncode(buffer: Buffer): string {
  return buffer
    .toString('base64')
    .replace(/\+/g, '-')
    .replace(/\//g, '_')
    .replace(/=/g, '');
}
```

```typescript
// services/auth.ts
import { generateCodeVerifier, generateCodeChallenge } from '../utils/pkce';

const KEYCLOAK_URL = 'http://localhost:8765/realms/authentication-service';
const CLIENT_ID = 'web-app';
const REDIRECT_URI = 'http://localhost:3000/callback';

export async function login() {
  // 1. Generate PKCE
  const verifier = generateCodeVerifier();
  const challenge = generateCodeChallenge(verifier);
  
  // 2. Store verifier
  sessionStorage.setItem('code_verifier', verifier);
  
  // 3. Generate state (CSRF protection)
  const state = generateCodeVerifier(); // Reuse function for random string
  sessionStorage.setItem('state', state);
  
  // 4. Redirect to Keycloak
  const authUrl = new URL(`${KEYCLOAK_URL}/protocol/openid-connect/auth`);
  authUrl.searchParams.set('response_type', 'code');
  authUrl.searchParams.set('client_id', CLIENT_ID);
  authUrl.searchParams.set('redirect_uri', REDIRECT_URI);
  authUrl.searchParams.set('scope', 'openid email profile');
  authUrl.searchParams.set('state', state);
  authUrl.searchParams.set('code_challenge', challenge);
  authUrl.searchParams.set('code_challenge_method', 'S256');
  
  window.location.href = authUrl.toString();
}

export async function handleCallback(code: string, state: string) {
  // 1. Verify state (CSRF protection)
  const storedState = sessionStorage.getItem('state');
  if (state !== storedState) {
    throw new Error('Invalid state parameter');
  }
  
  // 2. Get verifier
  const verifier = sessionStorage.getItem('code_verifier');
  if (!verifier) {
    throw new Error('Code verifier not found');
  }
  
  // 3. Exchange code for token
  const tokenUrl = `${KEYCLOAK_URL}/protocol/openid-connect/token`;
  const response = await fetch(tokenUrl, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/x-www-form-urlencoded',
    },
    body: new URLSearchParams({
      grant_type: 'authorization_code',
      code: code,
      client_id: CLIENT_ID,
      redirect_uri: REDIRECT_URI,
      code_verifier: verifier,
    }),
  });
  
  if (!response.ok) {
    throw new Error('Token exchange failed');
  }
  
  const tokens = await response.json();
  
  // 4. Store tokens
  sessionStorage.setItem('access_token', tokens.access_token);
  sessionStorage.setItem('refresh_token', tokens.refresh_token);
  sessionStorage.setItem('id_token', tokens.id_token);
  
  // 5. Clean up
  sessionStorage.removeItem('code_verifier');
  sessionStorage.removeItem('state');
  
  return tokens;
}
```

```typescript
// pages/CallbackPage.tsx
import { useEffect } from 'react';
import { useNavigate, useSearchParams } from 'react-router-dom';
import { handleCallback } from '../services/auth';

export default function CallbackPage() {
  const [searchParams] = useSearchParams();
  const navigate = useNavigate();
  
  useEffect(() => {
    const code = searchParams.get('code');
    const state = searchParams.get('state');
    
    if (code && state) {
      handleCallback(code, state)
        .then(() => {
          navigate('/dashboard');
        })
        .catch((error) => {
          console.error('Login failed:', error);
          navigate('/login');
        });
    }
  }, [searchParams, navigate]);
  
  return <div>Processing login...</div>;
}
```

### 🟡 Example 3: Spring Boot Backend (Verify Token)

```java
// SecurityConfiguration.java
@Configuration
@EnableWebFluxSecurity
public class SecurityConfiguration {
    
    @Bean
    public SecurityWebFilterChain securityWebFilterChain(ServerHttpSecurity http) {
        http
            .csrf(ServerHttpSecurity.CsrfSpec::disable)
            .authorizeExchange(exchange -> exchange
                .pathMatchers("/actuator/**").permitAll()
                .anyExchange().authenticated()
            )
            .oauth2ResourceServer(oauth2 -> oauth2
                .jwt(jwt -> jwt
                    .jwtAuthenticationConverter(jwtAuthenticationConverter())
                )
            );
        
        return http.build();
    }
    
    private Converter<Jwt, Mono<AbstractAuthenticationToken>> jwtAuthenticationConverter() {
        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(new KeycloakRoleConverter());
        return new ReactiveJwtAuthenticationConverterAdapter(converter);
    }
}
```

```yaml
# application.yaml
spring:
  security:
    oauth2:
      resourceserver:
        jwt:
          # Keycloak tự động fetch public keys để verify JWT
          issuer-uri: http://localhost:8765/realms/authentication-service
```

```java
// ProfileController.java
@RestController
@RequestMapping("/api/profile")
public class ProfileController {
    
    @GetMapping
    public ResponseEntity<ProfileResponse> getProfile(
            @AuthenticationPrincipal Jwt jwt) {
        
        // Extract user info từ JWT (đã verify bởi Spring Security)
        String userId = jwt.getSubject();
        String username = jwt.getClaim("preferred_username");
        String email = jwt.getClaim("email");
        List<String> roles = jwt.getClaimAsStringList("realm_access.roles");
        
        ProfileResponse profile = ProfileResponse.builder()
                .userId(userId)
                .username(username)
                .email(email)
                .roles(roles)
                .build();
        
        return ResponseEntity.ok(profile);
    }
}
```

---

## 8. Best Practices

### ✅ Do's

1. **✅ LUÔN dùng PKCE cho Public clients**
   ```typescript
   // ✅ ĐÚNG - SPA/Mobile với PKCE
   signIn("keycloak"); // NextAuth tự động PKCE
   ```

2. **✅ Dùng `state` parameter (CSRF protection)**
   ```typescript
   const state = generateRandomString();
   sessionStorage.setItem('state', state);
   authUrl.searchParams.set('state', state);
   ```

3. **✅ Dùng `S256` cho code_challenge_method**
   ```typescript
   // ✅ ĐÚNG - SHA256 hash
   code_challenge_method: 'S256'
   
   // ❌ SAI - Plain text (chỉ dùng khi không support SHA256)
   code_challenge_method: 'plain'
   ```

4. **✅ Store tokens securely**
   ```typescript
   // ✅ ĐÚNG - HttpOnly cookie (server-side)
   res.cookie('access_token', token, { httpOnly: true, secure: true });
   
   // ⚠️ OK - sessionStorage (SPA)
   sessionStorage.setItem('access_token', token);
   
   // ❌ SAI - localStorage (dễ bị XSS)
   localStorage.setItem('access_token', token);
   ```

5. **✅ Validate redirect_uri**
   ```java
   // Keycloak config
   Valid Redirect URIs: 
     - https://app.com/callback
     - http://localhost:3000/callback (dev only)
   
   // ❌ KHÔNG dùng wildcard: https://*
   ```

6. **✅ Use short-lived access tokens**
   ```yaml
   # Keycloak Realm Settings
   Access Token Lifespan: 5 minutes (300s)
   Refresh Token Lifespan: 30 minutes (1800s)
   ```

7. **✅ Implement token refresh**
   ```typescript
   async function refreshToken(refreshToken: string) {
     const response = await fetch(`${KEYCLOAK_URL}/protocol/openid-connect/token`, {
       method: 'POST',
       headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
       body: new URLSearchParams({
         grant_type: 'refresh_token',
         refresh_token: refreshToken,
         client_id: CLIENT_ID,
       }),
     });
     return response.json();
   }
   ```

### ❌ Don'ts

1. **❌ KHÔNG lưu client_secret trong frontend**
   ```typescript
   // ❌ SAI - Secret trong browser code
   const clientSecret = "SECRET123"; // Exposed!
   
   // ✅ ĐÚNG - Public client, no secret
   const clientId = "web-app"; // OK to expose
   ```

2. **❌ KHÔNG dùng Implicit Flow**
   ```
   // ❌ DEPRECATED - Implicit Flow
   response_type=token
   
   // ✅ ĐÚNG - Authorization Code + PKCE
   response_type=code
   ```

3. **❌ KHÔNG dùng Password Grant cho user login**
   ```
   // ❌ SAI - Password grant (deprecated)
   grant_type=password&username=user&password=pass
   
   // ✅ ĐÚNG - Authorization Code
   grant_type=authorization_code&code=ABC
   ```

4. **❌ KHÔNG skip state validation**
   ```typescript
   // ❌ SAI - Không check state (dễ bị CSRF)
   const code = searchParams.get('code');
   exchangeCode(code);
   
   // ✅ ĐÚNG - Validate state
   const state = searchParams.get('state');
   const storedState = sessionStorage.getItem('state');
   if (state !== storedState) throw new Error('CSRF detected');
   ```

5. **❌ KHÔNG hardcode redirect_uri**
   ```typescript
   // ❌ SAI - Hardcode
   const redirectUri = "http://localhost:3000/callback";
   
   // ✅ ĐÚNG - Environment variable
   const redirectUri = process.env.NEXT_PUBLIC_REDIRECT_URI;
   ```

### 🔒 Security Checklist

- [ ] ✅ Dùng PKCE cho Public clients
- [ ] ✅ Validate `state` parameter
- [ ] ✅ Validate `redirect_uri`
- [ ] ✅ Use HTTPS trong production
- [ ] ✅ Short-lived access tokens (5-15 minutes)
- [ ] ✅ HttpOnly cookies cho tokens (nếu có backend)
- [ ] ✅ Implement token refresh
- [ ] ✅ Revoke tokens khi logout
- [ ] ✅ Log authentication events
- [ ] ✅ Rate limit token endpoint

---

## 📚 References

### Official Specs

- [RFC 6749 - OAuth 2.0](https://datatracker.ietf.org/doc/html/rfc6749) (Authorization Code Flow)
- [RFC 7636 - PKCE](https://datatracker.ietf.org/doc/html/rfc7636)
- [OAuth 2.1 (Draft)](https://datatracker.ietf.org/doc/html/draft-ietf-oauth-v2-1-07)
- [OpenID Connect Core](https://openid.net/specs/openid-connect-core-1_0.html)

### Tools & Libraries

- [NextAuth.js](https://next-auth.js.org/) - Next.js authentication
- [Auth0](https://auth0.com/docs/flows/authorization-code-flow-with-pkce) - PKCE docs
- [Keycloak](https://www.keycloak.org/docs/latest/securing_apps/) - Securing apps
- [Spring Security OAuth2](https://spring.io/projects/spring-security-oauth)

### Further Reading

- [OAuth 2.0 Security Best Practices](https://datatracker.ietf.org/doc/html/draft-ietf-oauth-security-topics)
- [PKCE Explained](https://auth0.com/docs/get-started/authentication-and-authorization-flow/authorization-code-flow-with-pkce)
- [OAuth 2.1 Changes](https://oauth.net/2.1/)

---

## 🎯 Summary

### TL;DR

| Aspect | Classic | + PKCE |
|--------|---------|--------|
| **Use for** | Confidential clients | Public clients (SPA, Mobile) |
| **Secret** | ✅ Required | ❌ Not needed |
| **Security** | Good (with secret)<br>Poor (without) | Excellent |
| **Recommendation** | Legacy | ✅ **Modern standard** |

### Key Takeaways

1. ✅ **Authorization Code + PKCE** là standard hiện đại
2. ✅ Dùng cho **ALL Public clients** (SPA, Mobile, Desktop)
3. ✅ OAuth2.1 khuyến nghị dùng cho **ALL clients** (kể cả Confidential)
4. ✅ NextAuth.js tự động implement PKCE
5. ❌ Classic Authorization Code chỉ dùng cho legacy Confidential clients

---

**Created:** 2025-11-28  
**Last Updated:** 2025-11-28  
**Version:** 1.0
