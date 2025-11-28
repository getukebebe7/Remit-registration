### Remit Registration Service \- Postman Collection

This Postman collection exercises the Remit Registration Service REST API for customer onboarding and PIN management.

#### 1\. Prerequisites

- Running instance of the Remit Registration Service (default: `http://localhost:8080`)
- Firebase project with:
  - Service account configured in the app (`firebase.service-account-file`)
  - Ability to obtain Firebase ID tokens for test users
- Postman (desktop or web)

#### 2\. Importing the collection

1. Open Postman.
2. Click `Import`.
3. Select the exported collection file (for example `RemitRegistration.postman_collection.json`).
4. Optionally import an environment file (for example `RemitRegistration.postman_environment.json`).

#### 3\. Environment variables

Create/adjust a Postman environment with variables:

- `base_url` \= `http://localhost:8080`
- `firebase_id_token` \= a valid Firebase ID token for a test user

You can then use `{{base_url}}` and `{{firebase_id_token}}` in requests.

#### 4\. Auth header

For all endpoints that require authentication, the collection uses:

- Header `Authorization: Bearer {{firebase_id_token}}`

Update `firebase_id_token` in your environment before calling these endpoints.

#### 5\. Collection folders and requests

The collection is organized as:

1. **Auth**
   - **POST** `{{base_url}}/api/auth/register`  
     Body (JSON): `name`, `email`, `phone`, `pin`  
     Requires `Authorization` header with Firebase token.
   - **GET** `{{base_url}}/api/auth/login`  
     Returns the current customer profile. Requires `Authorization`.
   - **POST** `{{base_url}}/api/auth/forgot-pin`  
     Body (JSON): `emailOrPhone`  
     Does *not* require authentication.

2. **Customer**
   - **POST** `{{base_url}}/api/customer/change-pin`  
     Body (JSON): `oldPin`, `newPin`  
     Requires `Authorization`.
   - **POST** `{{base_url}}/api/customer/reset-pin`  
     Body (JSON): `emailOrPhone`, `resetCode`, `newPin`  
     Does *not* require authentication.

#### 6\. Typical workflow

1. Obtain a Firebase ID token for a new user, set it as `firebase_id_token`.
2. Call `Auth / register` to create a customer profile.
3. Call `Auth / login` to verify profile retrieval.
4. Call `Customer / change-pin` to update the PIN while authenticated.
5. Simulate forgotten PIN:
   - Call `Auth / forgot-pin` with `emailOrPhone`.
   - Retrieve the reset code from logs or your actual delivery channel.
   - Call `Customer / reset-pin` with `emailOrPhone`, `resetCode`, and `newPin`.

#### 7\. Error handling

The collection demonstrates common error cases:

- Invalid or expired reset code → HTTP `400`
- Wrong old PIN on change → HTTP `400`
- Unknown user (email/phone not found) → HTTP `404`
- Missing or invalid Firebase token → HTTP `401` / `403`  

