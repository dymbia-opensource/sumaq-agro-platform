# SumaqAgro Web Services API

The REST API covers accounts, cooperatives, subscriptions, farming, crop monitoring and harvest certification. This reference describes 81 operations in SpringDoc OpenAPI and four compatibility operations in the controllers. It was prepared from backend commit `bd2b058` with the `dev` profile.

| Environment | API base URL | Swagger UI | OpenAPI |
| --- | --- | --- | --- |
| Local development | `http://localhost:8080/api/v1` | <http://localhost:8080/swagger-ui/index.html> | <http://localhost:8080/v3/api-docs> |
| Railway | `https://sumaq-agro-platform-production.up.railway.app/api/v1` | <https://sumaq-agro-platform-production.up.railway.app/swagger-ui/index.html> | <https://sumaq-agro-platform-production.up.railway.app/v3/api-docs> |

## Conventions

- Paths include `/api/v1`. Replace sample IDs with records accessible to the authenticated account.
- Obtain an access token from [POST /api/v1/tokens](#op-generatetoken). Send `Authorization: Bearer <access-token>` on protected requests. Business rules can further restrict operations by role, ownership, cooperative membership or subscription.
- JSON request bodies use `Content-Type: application/json`. Satellite tiles and certificate documents return `image/png` and `application/pdf`.
- Examples are illustrative. Replace sample credentials, IDs, hashes and URLs with values from your environment. **Required** in the schema tables reflects declared schema fields. Conditional requirements are explained under the relevant endpoint.
- See the [MySQL schema](sumaqagro-schema.sql) for table definitions.

## Error responses

The shared REST layer represents application errors as `application/problem+json`. The payload can include `type`, `title`, `status`, `detail` and `instance`. Validation failures can add field details. Some controller and security responses have an empty body. Protected calls can receive `401` for a missing or invalid token and `403` when access is denied.

```json
{
  "type": "about:blank",
  "title": "Not Found",
  "status": 404,
  "detail": "The requested resource was not found.",
  "instance": "/api/v1/field-plots/123"
}
```

## Endpoint index

### IAM index

| Method and path | Operation |
| --- | --- |
| `POST /api/v1/authentication/password-recovery/requests` | [Request a password reset](#op-requestreset) |
| `POST /api/v1/authentication/password-recovery/resets` | [Reset the password](#op-resetpassword) |
| `GET /api/v1/roles` | [Get all roles](#op-getallroles) |
| `POST /api/v1/tokens` | [Create authentication token](#op-generatetoken) |
| `GET /api/v1/users` | [Get all users](#op-getallusers) |
| `POST /api/v1/users` | [Create user account](#op-createuser) |
| `GET /api/v1/users/{userId}` | [Get user by ID](#op-getuserbyid) |

### Profiles and Cooperatives index

| Method and path | Operation |
| --- | --- |
| `GET /api/v1/agronomist-assignments` | [Find assignments](#op-getassignments) |
| `POST /api/v1/agronomist-assignments` | [Assign an agronomist to a plot](#op-assignagronomisttoplot) |
| `GET /api/v1/agronomist-assignments/{assignmentId}` | [Get assignment by ID](#op-getassignmentbyid) |
| `POST /api/v1/agronomist-assignments/{assignmentId}/reassignments` | [Reassign the plot to another agronomist](#op-reassignagronomist) |
| `GET /api/v1/cooperative-members` | [Find cooperative members](#op-getmembers_1) |
| `GET /api/v1/cooperatives` | [Get cooperatives](#op-getcooperatives) |
| `POST /api/v1/cooperatives` | [Register a cooperative](#op-registercooperative) |
| `GET /api/v1/cooperatives/{cooperativeId}` | [Get cooperative by ID](#op-getcooperativebyid) |
| `PUT /api/v1/cooperatives/{cooperativeId}` | [Update cooperative](#op-updatecooperative) |
| `GET /api/v1/cooperatives/{cooperativeId}/invitations` | [Get the agronomist invitations of a cooperative](#op-getinvitations) |
| `POST /api/v1/cooperatives/{cooperativeId}/invitations` | [Invite an agronomist](#op-inviteagronomist) |
| `GET /api/v1/cooperatives/{cooperativeId}/member-candidates` | [Look up a producer to add as a member](#op-findmembercandidate) |
| `GET /api/v1/cooperatives/{cooperativeId}/members` | [Get members of a cooperative](#op-getmembers) |
| `POST /api/v1/cooperatives/{cooperativeId}/members` | [Add a member](#op-addmember) |
| `PUT /api/v1/cooperatives/{cooperativeId}/members/{memberId}/account` | [Link a member to his account](#op-linkmemberaccount) |
| `GET /api/v1/profiles` | [Get profiles](#op-getprofiles) |
| `GET /api/v1/profiles/{profileId}` | [Get profile by ID](#op-getprofilebyid) |
| `PATCH /api/v1/profiles/{profileId}` | [Update profile](#op-updateprofile) |

### Subscriptions and Payments index

| Method and path | Operation |
| --- | --- |
| `POST /api/v1/payment-notifications` | [Mercado Pago payment notification (webhook)](#op-receive) |
| `GET /api/v1/plans` | [Get the subscription plans](#op-getallplans) |
| `GET /api/v1/subscriptions/me` | [Get my subscription](#op-getmysubscription) |
| `POST /api/v1/subscriptions/me/cancellation` | [Cancel the renewal of my subscription](#op-cancelmysubscription) |
| `POST /api/v1/subscriptions/me/checkout-sessions` | [Start paying a plan with Mercado Pago](#op-startpaymentcheckout) |
| `POST /api/v1/subscriptions/me/payment-confirmations` | [Confirm a Mercado Pago payment](#op-confirmpayment) |
| `POST /api/v1/subscriptions/me/payment-reconciliations` | [Reconcile a checkout against Mercado Pago](#op-reconcilepayment) |
| `GET /api/v1/subscriptions/me/payments` | [Get my payments](#op-getmypayments) |
| `POST /api/v1/subscriptions/me/simulated-payments` | [Pay a plan with the demo checkout](#op-createsimulatedpayment) |

### Farming index

| Method and path | Operation |
| --- | --- |
| `GET /api/v1/campaign-ledgers/{campaignLedgerId}` | [Get a campaign ledger by ID](#op-getcampaignledgerbyid) |
| `POST /api/v1/campaign-ledgers/{campaignLedgerId}/expenses` | [Record a campaign expense](#op-recordexpense) |
| `POST /api/v1/campaign-ledgers/{campaignLedgerId}/expenses/freight` | [Record a legacy freight expense](#op-legacyexpensefreight) |
| `POST /api/v1/campaign-ledgers/{campaignLedgerId}/expenses/inputs` | [Record a legacy inputs expense](#op-legacyexpenseinputs) |
| `POST /api/v1/campaign-ledgers/{campaignLedgerId}/expenses/labor` | [Record a legacy labor expense](#op-legacyexpenselabor) |
| `PUT /api/v1/campaign-ledgers/{campaignLedgerId}/yield-estimate` | [Record the yield of a campaign](#op-estimatecampaignyield) |
| `POST /api/v1/crop-campaigns` | [Start a crop campaign](#op-startcropcampaign) |
| `GET /api/v1/crop-campaigns/{cropCampaignId}` | [Get a crop campaign by ID](#op-getcropcampaignbyid) |
| `PATCH /api/v1/crop-campaigns/{cropCampaignId}` | [Update a crop campaign](#op-updatecropcampaign) |
| `GET /api/v1/crop-campaigns/{cropCampaignId}/campaign-ledger` | [Get the campaign ledger of a crop campaign](#op-getcampaignledgerbycropcampaignid) |
| `POST /api/v1/crop-campaigns/{cropCampaignId}/closures` | [Close a crop campaign](#op-closecropcampaign) |
| `GET /api/v1/field-plots` | [Get the field plots of a producer](#op-getfieldplotsbyowneruserid) |
| `POST /api/v1/field-plots` | [Register a field plot](#op-registerfieldplot) |
| `GET /api/v1/field-plots/{fieldPlotId}` | [Get a field plot by ID](#op-getfieldplotbyid) |
| `GET /api/v1/field-plots/{fieldPlotId}/crop-campaigns` | [Get the crop campaigns of a field plot](#op-getcropcampaignsbyfieldplotid) |
| `PUT /api/v1/field-plots/{fieldPlotId}/polygon` | [Delineate the polygon of a field plot](#op-delineateboundary) |
| `PUT /api/v1/field-plots/{fieldPlotId}/soil-baseline` | [Record the soil baseline of a field plot](#op-recordsoilbaseline) |

### Crop Monitoring and Advisory index

| Method and path | Operation |
| --- | --- |
| `GET /api/v1/agroclimatic-alerts` | [Get agroclimatic alerts by region](#op-getagroclimaticalertsbyregion) |
| `GET /api/v1/climate-forecasts` | [Get climate forecasts by region](#op-getclimateforecastsbyregion) |
| `POST /api/v1/climate-forecasts/imports` | [Import the weather forecast of a plot from AgroMonitoring](#op-importclimateforecast) |
| `GET /api/v1/field-inspections` | [Get all field inspections by plot ID](#op-getallfieldinspectionsbyplotid) |
| `POST /api/v1/field-inspections` | [Schedule a field inspection](#op-schedulefieldinspection) |
| `GET /api/v1/field-inspections/{fieldInspectionId}` | [Get a field inspection by ID](#op-getfieldinspectionbyid) |
| `POST /api/v1/field-inspections/{fieldInspectionId}/completion` | [Complete a field inspection](#op-completefieldinspection) |
| `GET /api/v1/pest-reports` | [Get all pest reports by plot ID](#op-getallpestreportsbyplotid) |
| `POST /api/v1/pest-reports` | [Record a pest report](#op-recordpestreport) |
| `DELETE /api/v1/pest-reports/{pestReportId}` | [Delete a pest report](#op-deletepestreport) |
| `GET /api/v1/pest-reports/{pestReportId}` | [Get a pest report by ID](#op-getpestreportbyid) |
| `GET /api/v1/regional-bulletins` | [Get regional bulletins by region](#op-getregionalbulletinsbyregion) |
| `POST /api/v1/regional-bulletins` | [Publish a regional bulletin](#op-publishregionalbulletin) |
| `GET /api/v1/satellite-observations` | [Get satellite observations by plot ID](#op-getsatelliteobservationsbyplotid) |
| `POST /api/v1/satellite-observations/imports` | [Import a satellite observation](#op-importsatelliteobservation) |
| `POST /api/v1/satellite-observations/imports/latest` | [Import the latest satellite observation (legacy)](#op-legacylatestimport) |
| `GET /api/v1/satellite-observations/{observationId}/imagery` | [Get available image layers for the exact saved capture](#op-getsatelliteimagery) |
| `GET /api/v1/satellite-observations/{observationId}/imagery/{index}/{zoom}/{x}/{y}` | [Get one original satellite index tile; indices are NDVI and NDWI](#op-getsatelliteimagerytile) |
| `GET /api/v1/technical-prescriptions` | [Get technical prescriptions by plot ID](#op-gettechnicalprescriptionsbyplotid) |
| `POST /api/v1/technical-prescriptions` | [Issue a technical prescription](#op-issuetechnicalprescription) |
| `GET /api/v1/technical-prescriptions/{technicalPrescriptionId}` | [Get a technical prescription by ID](#op-gettechnicalprescriptionbyid) |
| `POST /api/v1/technical-prescriptions/{technicalPrescriptionId}/application` | [Register the application of a technical prescription](#op-registertechnicalprescriptionapplication) |

### Certification index

| Method and path | Operation |
| --- | --- |
| `GET /api/v1/harvest-batches` | [Get the harvest batches of a cooperative](#op-getharvestbatchesbycooperativeid) |
| `POST /api/v1/harvest-batches` | [Register a harvest batch](#op-registerharvestbatch) |
| `GET /api/v1/harvest-batches/{harvestBatchId}` | [Get a harvest batch by ID](#op-getharvestbatchbyid) |
| `POST /api/v1/harvest-batches/{harvestBatchId}/coffee-cupping` | [Record a coffee cupping](#op-cupcoffee) |
| `POST /api/v1/harvest-batches/{harvestBatchId}/potato-calibers` | [Grade potato calibers](#op-gradepotatocalibers) |
| `POST /api/v1/harvest-batches/{harvestBatchId}/sample` | [Extract a representative sample](#op-extractrepresentativesample) |
| `POST /api/v1/harvest-batches/{harvestBatchId}/weight` | [Weigh a harvest batch](#op-weighharvestbatch) |
| `GET /api/v1/public/traceability` | [Verify a quality certificate](#op-verify) |
| `GET /api/v1/quality-certificates` | [Get a quality certificate by number](#op-getqualitycertificatebynumber) |
| `POST /api/v1/quality-certificates` | [Issue a quality certificate](#op-issuequalitycertificate) |
| `GET /api/v1/quality-certificates/{qualityCertificateId}/document` | [Download a quality certificate](#op-getqualitycertificatedocument) |
| `POST /api/v1/quality-certificates/{qualityCertificateId}/revocation` | [Revoke a quality certificate](#op-revokequalitycertificate) |

## Endpoint reference

### IAM

<a id="op-requestreset"></a>
#### `POST /api/v1/authentication/password-recovery/requests`

Request a password reset.

Emails a reset link when the account exists. It always answers the same, so it does not reveal which emails have an account.

**Access** — Public.

**Request body** — `application/json`, [RequestPasswordResetResource](#resource-requestpasswordresetresource) (required).

**Example request**

```http
POST /api/v1/authentication/password-recovery/requests
Content-Type: application/json

{
  "email": "ana.quispe@example.com"
}
```

| Status | Meaning | Response |
| --- | --- | --- |
| `202` | Request accepted | Empty body. |
| `400` | Invalid email | See [error responses](#error-responses). |

<a id="op-resetpassword"></a>
#### `POST /api/v1/authentication/password-recovery/resets`

Reset the password.

Sets a new password with the token of the reset email, while the token is still valid.

**Access** — Public.

**Request body** — `application/json`, [ResetPasswordResource](#resource-resetpasswordresource) (required).

**Example request**

```http
POST /api/v1/authentication/password-recovery/resets
Content-Type: application/json

{
  "token": "<token>",
  "newPassword": "<new-password-at-least-8-characters>"
}
```

| Status | Meaning | Response |
| --- | --- | --- |
| `204` | Password changed | Empty body. |
| `400` | Invalid password, or the token is invalid, used or expired | See [error responses](#error-responses). |

<a id="op-getallroles"></a>
#### `GET /api/v1/roles`

Get all roles.

Retrieves a list of all available system roles.

**Access** — Bearer token.

**Example request**

```http
GET /api/v1/roles
Authorization: Bearer <access-token>
```

| Status | Meaning | Response |
| --- | --- | --- |
| `200` | Roles retrieved successfully | `application/json` · array of [RoleResponse](#resource-roleresponse) |
| `401` | Unauthorized - JWT token required or invalid | See [error responses](#error-responses). |
| `403` | Forbidden - Insufficient permissions | See [error responses](#error-responses). |

**Example response** — `200 OK`

```json
[
  {
    "id": 1,
    "name": "ROLE_FARMER"
  }
]
```

<a id="op-generatetoken"></a>
#### `POST /api/v1/tokens`

Create authentication token.

**Access** — Public.

**Request body** — `application/json`, [SignInRequest](#resource-signinrequest) (required).

**Example request**

```http
POST /api/v1/tokens
Content-Type: application/json

{
  "email": "ana@example.com",
  "password": "<password-at-least-8-characters>"
}
```

| Status | Meaning | Response |
| --- | --- | --- |
| `200` | Token issued successfully | `application/json` · [AuthenticatedUserResponse](#resource-authenticateduserresponse) |
| `400` | Invalid request body | See [error responses](#error-responses). |
| `401` | Invalid email or password | See [error responses](#error-responses). |

**Example response** — `200 OK`

```json
{
  "id": 1,
  "email": "ana.quispe@example.com",
  "roles": [
    "ROLE_FARMER"
  ],
  "token": "<token>",
  "fullName": "Ana Quispe"
}
```

<a id="op-getallusers"></a>
#### `GET /api/v1/users`

Get all users.

Retrieves a list of all users in the system with their roles.

**Access** — Bearer token.

**Example request**

```http
GET /api/v1/users
Authorization: Bearer <access-token>
```

| Status | Meaning | Response |
| --- | --- | --- |
| `200` | Users retrieved successfully | `application/json` · array of [UserResponse](#resource-userresponse) |
| `401` | Unauthorized - JWT token required or invalid | See [error responses](#error-responses). |
| `403` | Forbidden - Insufficient permissions | See [error responses](#error-responses). |

**Example response** — `200 OK`

```json
[
  {
    "id": 1,
    "email": "ana.quispe@example.com",
    "roles": [
      "ROLE_FARMER"
    ]
  }
]
```

<a id="op-createuser"></a>
#### `POST /api/v1/users`

Create user account.

Registers a user account and creates its profile.

Choose exactly one role: `ROLE_FARMER`, `ROLE_COOPERATIVE_DIRECTOR` or `ROLE_AGRONOMIST`.

**Access** — Public.

**Request body** — `application/json`, [SignUpRequest](#resource-signuprequest) (required).

**Example request**

```http
POST /api/v1/users
Content-Type: application/json

{
  "email": "ana.quispe@example.com",
  "password": "<password-at-least-8-characters>",
  "roles": [
    "ROLE_FARMER"
  ],
  "profile": {
    "firstName": "Ana",
    "lastName": "Quispe"
  }
}
```

| Status | Meaning | Response |
| --- | --- | --- |
| `201` | Account and profile created | `application/json` · [UserResponse](#resource-userresponse) |
| `400` | Invalid registration data | See [error responses](#error-responses). |
| `409` | Email already registered | See [error responses](#error-responses). |

**Example response** — `201 Created`

```json
{
  "id": 1,
  "email": "ana.quispe@example.com",
  "roles": [
    "ROLE_FARMER"
  ]
}
```

<a id="op-getuserbyid"></a>
#### `GET /api/v1/users/{userId}`

Get user by ID.

Retrieves a specific user's information by unique identifier.

**Access** — Bearer token.

| Parameter | In | Required | Type | Description |
| --- | --- | --- | --- | --- |
| `userId` | path | Yes | integer (int64) | Unique user identifier |

**Example request**

```http
GET /api/v1/users/1
Authorization: Bearer <access-token>
```

| Status | Meaning | Response |
| --- | --- | --- |
| `200` | User retrieved successfully | `application/json` · [UserResponse](#resource-userresponse) |
| `401` | Unauthorized - JWT token required or invalid | See [error responses](#error-responses). |
| `403` | Forbidden - Insufficient permissions | See [error responses](#error-responses). |
| `404` | User not found | See [error responses](#error-responses). |

**Example response** — `200 OK`

```json
{
  "id": 1,
  "email": "ana.quispe@example.com",
  "roles": [
    "ROLE_FARMER"
  ]
}
```

### Profiles and Cooperatives

<a id="op-getassignments"></a>
#### `GET /api/v1/agronomist-assignments`

Find assignments.

Send at most one filter: cooperativeId, producerUserId, agronomistUserId or plotId. Without filters it returns every assignment. Always returns a list.

**Access** — Bearer token.

| Parameter | In | Required | Type | Description |
| --- | --- | --- | --- | --- |
| `cooperativeId` | query | No | integer (int64) | Cooperative id |
| `producerUserId` | query | No | integer (int64) | Plot owner user id |
| `agronomistUserId` | query | No | integer (int64) | Agronomist user id |
| `plotId` | query | No | integer (int64) | Plot id |

**Example request**

```http
GET /api/v1/agronomist-assignments
Authorization: Bearer <access-token>
```

| Status | Meaning | Response |
| --- | --- | --- |
| `200` | Assignments retrieved | `application/json` · array of [AgronomistAssignmentResponse](#resource-agronomistassignmentresponse) |

**Example response** — `200 OK`

```json
[
  {
    "id": 1,
    "cooperativeId": 1,
    "agronomistUserId": 4,
    "plotId": 1,
    "producerUserId": 1,
    "assignedAt": "2026-10-15T14:00:00Z",
    "active": true,
    "status": "ACTIVE",
    "history": [
      {
        "agronomistUserId": 4,
        "assignedAt": "2026-10-15T14:00:00Z",
        "endedAt": "2026-11-10T09:00:00Z"
      }
    ]
  }
]
```

<a id="op-assignagronomisttoplot"></a>
#### `POST /api/v1/agronomist-assignments`

Assign an agronomist to a plot.

The cooperative director assigns an agronomist to the plot of a member (US-20). The plot owner is read from Field Management and must be an active member of the cooperative.

**Access** — Bearer token with the `ROLE_COOPERATIVE_DIRECTOR` role.

**Request body** — `application/json`, [AssignAgronomistToPlotRequest](#resource-assignagronomisttoplotrequest) (required).

**Example request**

```http
POST /api/v1/agronomist-assignments
Authorization: Bearer <access-token>
Content-Type: application/json

{
  "cooperativeId": 1,
  "agronomistUserId": 4,
  "plotId": 1
}
```

| Status | Meaning | Response |
| --- | --- | --- |
| `201` | Agronomist assigned | `application/json` · [AgronomistAssignmentResponse](#resource-agronomistassignmentresponse) |
| `400` | Invalid input data or user is not an agronomist | See [error responses](#error-responses). |
| `404` | Cooperative or plot not found | See [error responses](#error-responses). |
| `409` | The plot already has an active assignment | See [error responses](#error-responses). |
| `422` | The plot owner is not a member of the cooperative | See [error responses](#error-responses). |

**Example response** — `201 Created`

```json
{
  "id": 1,
  "cooperativeId": 1,
  "agronomistUserId": 4,
  "plotId": 1,
  "producerUserId": 1,
  "assignedAt": "2026-10-15T14:00:00Z",
  "active": true,
  "status": "ACTIVE",
  "history": [
    {
      "agronomistUserId": 4,
      "assignedAt": "2026-10-15T14:00:00Z",
      "endedAt": "2026-11-10T09:00:00Z"
    }
  ]
}
```

<a id="op-getassignmentbyid"></a>
#### `GET /api/v1/agronomist-assignments/{assignmentId}`

Get assignment by ID.

Retrieves an agronomist assignment by its unique identifier.

**Access** — Bearer token.

| Parameter | In | Required | Type | Description |
| --- | --- | --- | --- | --- |
| `assignmentId` | path | Yes | integer (int64) | Assignment unique identifier |

**Example request**

```http
GET /api/v1/agronomist-assignments/1
Authorization: Bearer <access-token>
```

| Status | Meaning | Response |
| --- | --- | --- |
| `200` | Assignment found | `application/json` · [AgronomistAssignmentResponse](#resource-agronomistassignmentresponse) |
| `404` | Assignment not found | See [error responses](#error-responses). |

**Example response** — `200 OK`

```json
{
  "id": 1,
  "cooperativeId": 1,
  "agronomistUserId": 4,
  "plotId": 1,
  "producerUserId": 1,
  "assignedAt": "2026-10-15T14:00:00Z",
  "active": true,
  "status": "ACTIVE",
  "history": [
    {
      "agronomistUserId": 4,
      "assignedAt": "2026-10-15T14:00:00Z",
      "endedAt": "2026-11-10T09:00:00Z"
    }
  ]
}
```

<a id="op-reassignagronomist"></a>
#### `POST /api/v1/agronomist-assignments/{assignmentId}/reassignments`

Reassign the plot to another agronomist.

Gives the plot to another agronomist. The previous agronomist is saved in the history.

**Access** — Bearer token with the `ROLE_COOPERATIVE_DIRECTOR` role.

| Parameter | In | Required | Type | Description |
| --- | --- | --- | --- | --- |
| `assignmentId` | path | Yes | integer (int64) | Assignment unique identifier |

**Request body** — `application/json`, [ReassignAgronomistRequest](#resource-reassignagronomistrequest) (required).

**Example request**

```http
POST /api/v1/agronomist-assignments/1/reassignments
Authorization: Bearer <access-token>
Content-Type: application/json

{
  "agronomistUserId": 5
}
```

| Status | Meaning | Response |
| --- | --- | --- |
| `200` | Assignment updated | `application/json` · [AgronomistAssignmentResponse](#resource-agronomistassignmentresponse) |
| `400` | Invalid input data or user is not an agronomist | See [error responses](#error-responses). |
| `404` | Assignment not found | See [error responses](#error-responses). |

**Example response** — `200 OK`

```json
{
  "id": 1,
  "cooperativeId": 1,
  "agronomistUserId": 4,
  "plotId": 1,
  "producerUserId": 1,
  "assignedAt": "2026-10-15T14:00:00Z",
  "active": true,
  "status": "ACTIVE",
  "history": [
    {
      "agronomistUserId": 4,
      "assignedAt": "2026-10-15T14:00:00Z",
      "endedAt": "2026-11-10T09:00:00Z"
    }
  ]
}
```

<a id="op-getmembers_1"></a>
#### `GET /api/v1/cooperative-members`

Find cooperative members.

Send 'cooperativeId' for the member list of a cooperative, or 'userId' for the memberships of a user.

**Access** — Bearer token.

| Parameter | In | Required | Type | Description |
| --- | --- | --- | --- | --- |
| `cooperativeId` | query | No | integer (int64) | Cooperative id |
| `userId` | query | No | integer (int64) | IAM user id of the member |

**Example request**

```http
GET /api/v1/cooperative-members
Authorization: Bearer <access-token>
```

| Status | Meaning | Response |
| --- | --- | --- |
| `200` | Members retrieved | `application/json` · array of [CooperativeMemberResponse](#resource-cooperativememberresponse) |
| `400` | Neither cooperativeId nor userId was sent | See [error responses](#error-responses). |

**Example response** — `200 OK`

```json
[
  {
    "id": 11,
    "cooperativeId": 1,
    "dni": "45678912",
    "firstName": "Guillermo",
    "lastName": "Quispe",
    "fullName": "Guillermo Quispe",
    "community": "Sicaya",
    "joinedAt": "2024-03-15",
    "active": true,
    "userId": 1
  }
]
```

<a id="op-getcooperatives"></a>
#### `GET /api/v1/cooperatives`

Get cooperatives.

Retrieves all cooperatives, or the ones managed by a director when 'directorUserId' is sent.

**Access** — Bearer token.

| Parameter | In | Required | Type | Description |
| --- | --- | --- | --- | --- |
| `directorUserId` | query | No | integer (int64) | IAM user id of the director (optional filter) |

**Example request**

```http
GET /api/v1/cooperatives
Authorization: Bearer <access-token>
```

| Status | Meaning | Response |
| --- | --- | --- |
| `200` | Cooperatives retrieved | `application/json` · array of [CooperativeResponse](#resource-cooperativeresponse) |

**Example response** — `200 OK`

```json
[
  {
    "id": 1,
    "ruc": "20612345678",
    "businessName": "Cooperativa Agraria Valle del Mantaro",
    "region": "Junín - Valle del Mantaro",
    "managerUserId": 3,
    "institutionalEmail": "contacto@valledelmantaro.pe",
    "legalRepresentative": "Cristian Santana",
    "headquartersAddress": "Av. Ferrocarril 123, Huancayo",
    "switchboardPhone": "+51 64 555 200"
  }
]
```

<a id="op-registercooperative"></a>
#### `POST /api/v1/cooperatives`

Register a cooperative.

Registers a cooperative with its RUC, business name and region (US-17).

**Access** — Bearer token with the `ROLE_COOPERATIVE_DIRECTOR` role.

**Request body** — `application/json`, [RegisterCooperativeRequest](#resource-registercooperativerequest) (required).

**Example request**

```http
POST /api/v1/cooperatives
Authorization: Bearer <access-token>
Content-Type: application/json

{
  "ruc": "20612345678",
  "businessName": "Cooperativa Agraria Valle del Mantaro",
  "region": "Junín",
  "managerUserId": 3
}
```

| Status | Meaning | Response |
| --- | --- | --- |
| `201` | Cooperative registered | `application/json` · [CooperativeResponse](#resource-cooperativeresponse) |
| `400` | Invalid input data | See [error responses](#error-responses). |
| `403` | The director registers a cooperative in another name | See [error responses](#error-responses). |
| `409` | RUC already registered | See [error responses](#error-responses). |

**Example response** — `201 Created`

```json
{
  "id": 1,
  "ruc": "20612345678",
  "businessName": "Cooperativa Agraria Valle del Mantaro",
  "region": "Junín - Valle del Mantaro",
  "managerUserId": 3,
  "institutionalEmail": "contacto@valledelmantaro.pe",
  "legalRepresentative": "Cristian Santana",
  "headquartersAddress": "Av. Ferrocarril 123, Huancayo",
  "switchboardPhone": "+51 64 555 200"
}
```

<a id="op-getcooperativebyid"></a>
#### `GET /api/v1/cooperatives/{cooperativeId}`

Get cooperative by ID.

Retrieves a cooperative by its unique identifier.

**Access** — Bearer token.

| Parameter | In | Required | Type | Description |
| --- | --- | --- | --- | --- |
| `cooperativeId` | path | Yes | integer (int64) | Cooperative unique identifier |

**Example request**

```http
GET /api/v1/cooperatives/1
Authorization: Bearer <access-token>
```

| Status | Meaning | Response |
| --- | --- | --- |
| `200` | Cooperative found | `application/json` · [CooperativeResponse](#resource-cooperativeresponse) |
| `404` | Cooperative not found | See [error responses](#error-responses). |

**Example response** — `200 OK`

```json
{
  "id": 1,
  "ruc": "20612345678",
  "businessName": "Cooperativa Agraria Valle del Mantaro",
  "region": "Junín - Valle del Mantaro",
  "managerUserId": 3,
  "institutionalEmail": "contacto@valledelmantaro.pe",
  "legalRepresentative": "Cristian Santana",
  "headquartersAddress": "Av. Ferrocarril 123, Huancayo",
  "switchboardPhone": "+51 64 555 200"
}
```

<a id="op-updatecooperative"></a>
#### `PUT /api/v1/cooperatives/{cooperativeId}`

Update cooperative.

Updates the institutional data of a cooperative (settings view). All fields are required.

**Access** — Bearer token with the `ROLE_COOPERATIVE_DIRECTOR` role.

| Parameter | In | Required | Type | Description |
| --- | --- | --- | --- | --- |
| `cooperativeId` | path | Yes | integer (int64) | Cooperative unique identifier |

**Request body** — `application/json`, [UpdateCooperativeRequest](#resource-updatecooperativerequest) (required).

**Example request**

```http
PUT /api/v1/cooperatives/1
Authorization: Bearer <access-token>
Content-Type: application/json

{
  "ruc": "20612345678",
  "businessName": "Cooperativa Agraria Valle del Mantaro",
  "region": "Junín",
  "institutionalEmail": "contacto@valledelmantaro.pe",
  "legalRepresentative": "Cristian Santana",
  "headquartersAddress": "Av. Ferrocarril 123, Huancayo",
  "switchboardPhone": "+51 64 555 200"
}
```

| Status | Meaning | Response |
| --- | --- | --- |
| `200` | Cooperative updated | `application/json` · [CooperativeResponse](#resource-cooperativeresponse) |
| `400` | Invalid input data | See [error responses](#error-responses). |
| `404` | Cooperative not found | See [error responses](#error-responses). |
| `409` | RUC belongs to another cooperative | See [error responses](#error-responses). |

**Example response** — `200 OK`

```json
{
  "id": 1,
  "ruc": "20612345678",
  "businessName": "Cooperativa Agraria Valle del Mantaro",
  "region": "Junín - Valle del Mantaro",
  "managerUserId": 3,
  "institutionalEmail": "contacto@valledelmantaro.pe",
  "legalRepresentative": "Cristian Santana",
  "headquartersAddress": "Av. Ferrocarril 123, Huancayo",
  "switchboardPhone": "+51 64 555 200"
}
```

<a id="op-getinvitations"></a>
#### `GET /api/v1/cooperatives/{cooperativeId}/invitations`

Get the agronomist invitations of a cooperative.

Pending and accepted invitations. The accepted ones carry the user id of the agronomist: they are the technical team the director can assign to the plots of the members.

**Access** — Bearer token with the `ROLE_COOPERATIVE_DIRECTOR` role.

| Parameter | In | Required | Type | Description |
| --- | --- | --- | --- | --- |
| `cooperativeId` | path | Yes | integer (int64) | Cooperative unique identifier |

**Example request**

```http
GET /api/v1/cooperatives/1/invitations
Authorization: Bearer <access-token>
```

| Status | Meaning | Response |
| --- | --- | --- |
| `200` | Invitations retrieved | `application/json` · array of [AgronomistInvitationResponse](#resource-agronomistinvitationresponse) |
| `404` | Cooperative not found | See [error responses](#error-responses). |

**Example response** — `200 OK`

```json
[
  {
    "id": 1,
    "cooperativeId": 1,
    "email": "juan.morales@agro.pe",
    "status": "PENDING",
    "sentAt": "2026-11-13T15:00:00Z",
    "agronomistUserId": 7
  }
]
```

<a id="op-inviteagronomist"></a>
#### `POST /api/v1/cooperatives/{cooperativeId}/invitations`

Invite an agronomist.

Creates an invitation with a unique token for an agronomist (US-19). An agronomist who already has an account with that email joins the technical team at once.

**Access** — Bearer token with the `ROLE_COOPERATIVE_DIRECTOR` role.

| Parameter | In | Required | Type | Description |
| --- | --- | --- | --- | --- |
| `cooperativeId` | path | Yes | integer (int64) | Cooperative unique identifier |

**Request body** — `application/json`, [InviteAgronomistRequest](#resource-inviteagronomistrequest) (required).

**Example request**

```http
POST /api/v1/cooperatives/1/invitations
Authorization: Bearer <access-token>
Content-Type: application/json

{
  "email": "juan.morales@agro.pe"
}
```

| Status | Meaning | Response |
| --- | --- | --- |
| `201` | Invitation created | `application/json` · [AgronomistInvitationResponse](#resource-agronomistinvitationresponse) |
| `400` | Invalid email or email already invited | See [error responses](#error-responses). |
| `404` | Cooperative not found | See [error responses](#error-responses). |

**Example response** — `201 Created`

```json
{
  "id": 1,
  "cooperativeId": 1,
  "email": "juan.morales@agro.pe",
  "status": "PENDING",
  "sentAt": "2026-11-13T15:00:00Z",
  "agronomistUserId": 7
}
```

<a id="op-findmembercandidate"></a>
#### `GET /api/v1/cooperatives/{cooperativeId}/member-candidates`

Look up a producer to add as a member.

Finds the producer account that uses an email and returns the data of its profile (names, DNI and phone), so the director does not type them again. Only the director of the cooperative may ask.

**Access** — Bearer token with the `ROLE_COOPERATIVE_DIRECTOR` role.

| Parameter | In | Required | Type | Description |
| --- | --- | --- | --- | --- |
| `cooperativeId` | path | Yes | integer (int64) | Cooperative unique identifier |
| `email` | query | Yes | string | Email of the producer account |

**Example request**

```http
GET /api/v1/cooperatives/1/member-candidates?email=guillermo.quispe%40gmail.com
Authorization: Bearer <access-token>
```

| Status | Meaning | Response |
| --- | --- | --- |
| `200` | Producer found | `application/json` · [MemberCandidateResponse](#resource-membercandidateresponse) |
| `404` | Cooperative not found or no producer account uses the email | See [error responses](#error-responses). |

**Example response** — `200 OK`

```json
{
  "userId": 9,
  "email": "guillermo.quispe@gmail.com",
  "firstName": "Guillermo",
  "lastName": "Quispe",
  "dni": "45678912",
  "phoneNumber": "+51 987 654 321",
  "sector": "El Mirador",
  "alreadyMember": false
}
```

<a id="op-getmembers"></a>
#### `GET /api/v1/cooperatives/{cooperativeId}/members`

Get members of a cooperative.

Retrieves the member list of a cooperative.

**Access** — Bearer token.

| Parameter | In | Required | Type | Description |
| --- | --- | --- | --- | --- |
| `cooperativeId` | path | Yes | integer (int64) | Cooperative unique identifier |

**Example request**

```http
GET /api/v1/cooperatives/1/members
Authorization: Bearer <access-token>
```

| Status | Meaning | Response |
| --- | --- | --- |
| `200` | Members retrieved | `application/json` · array of [CooperativeMemberResponse](#resource-cooperativememberresponse) |
| `404` | Cooperative not found | See [error responses](#error-responses). |

**Example response** — `200 OK`

```json
[
  {
    "id": 11,
    "cooperativeId": 1,
    "dni": "45678912",
    "firstName": "Guillermo",
    "lastName": "Quispe",
    "fullName": "Guillermo Quispe",
    "community": "Sicaya",
    "joinedAt": "2024-03-15",
    "active": true,
    "userId": 1
  }
]
```

<a id="op-addmember"></a>
#### `POST /api/v1/cooperatives/{cooperativeId}/members`

Add a member.

Adds a producer to the member list of the cooperative (US-18).

**Access** — Bearer token with the `ROLE_COOPERATIVE_DIRECTOR` role.

| Parameter | In | Required | Type | Description |
| --- | --- | --- | --- | --- |
| `cooperativeId` | path | Yes | integer (int64) | Cooperative unique identifier |

**Request body** — `application/json`, [AddCooperativeMemberRequest](#resource-addcooperativememberrequest) (required).

**Example request**

```http
POST /api/v1/cooperatives/1/members
Authorization: Bearer <access-token>
Content-Type: application/json

{
  "dni": "45678912",
  "firstName": "Guillermo",
  "lastName": "Quispe",
  "community": "Sicaya",
  "joinedAt": "2024-03-15",
  "email": "guillermo.quispe@gmail.com"
}
```

| Status | Meaning | Response |
| --- | --- | --- |
| `201` | Member added | `application/json` · [CooperativeMemberResponse](#resource-cooperativememberresponse) |
| `400` | Invalid input data or DNI already in the cooperative | See [error responses](#error-responses). |
| `404` | Cooperative not found | See [error responses](#error-responses). |

**Example response** — `201 Created`

```json
{
  "id": 11,
  "cooperativeId": 1,
  "dni": "45678912",
  "firstName": "Guillermo",
  "lastName": "Quispe",
  "fullName": "Guillermo Quispe",
  "community": "Sicaya",
  "joinedAt": "2024-03-15",
  "active": true,
  "userId": 1
}
```

<a id="op-linkmemberaccount"></a>
#### `PUT /api/v1/cooperatives/{cooperativeId}/members/{memberId}/account`

Link a member to his account.

Links a member registered without an account to the producer account that uses the given email.

**Access** — Bearer token with the `ROLE_COOPERATIVE_DIRECTOR` role.

| Parameter | In | Required | Type | Description |
| --- | --- | --- | --- | --- |
| `cooperativeId` | path | Yes | integer (int64) | Cooperative unique identifier |
| `memberId` | path | Yes | integer (int64) | Member unique identifier |

**Request body** — `application/json`, [LinkCooperativeMemberAccountRequest](#resource-linkcooperativememberaccountrequest) (required).

**Example request**

```http
PUT /api/v1/cooperatives/1/members/11/account
Authorization: Bearer <access-token>
Content-Type: application/json

{
  "email": "guillermo.quispe@gmail.com"
}
```

| Status | Meaning | Response |
| --- | --- | --- |
| `200` | Member linked | `application/json` · [CooperativeMemberResponse](#resource-cooperativememberresponse) |
| `400` | Invalid email | See [error responses](#error-responses). |
| `404` | Cooperative or member not found | See [error responses](#error-responses). |
| `409` | The member already has an account | See [error responses](#error-responses). |
| `422` | No producer account uses the email | See [error responses](#error-responses). |

**Example response** — `200 OK`

```json
{
  "id": 11,
  "cooperativeId": 1,
  "dni": "45678912",
  "firstName": "Guillermo",
  "lastName": "Quispe",
  "fullName": "Guillermo Quispe",
  "community": "Sicaya",
  "joinedAt": "2024-03-15",
  "active": true,
  "userId": 1
}
```

<a id="op-getprofiles"></a>
#### `GET /api/v1/profiles`

Get profiles.

Returns the profile of the user given in 'userId', or the caller's own profile when it is not sent. Always returns a list. The phone, email and DNI are only shown to the owner; other users only see the name.

**Access** — Bearer token.

| Parameter | In | Required | Type | Description |
| --- | --- | --- | --- | --- |
| `userId` | query | No | integer (int64) | IAM user id (optional filter) |

**Example request**

```http
GET /api/v1/profiles
Authorization: Bearer <access-token>
```

| Status | Meaning | Response |
| --- | --- | --- |
| `200` | Profiles retrieved | `application/json` · array of [ProfileResponse](#resource-profileresponse) |
| `400` | Invalid user id | See [error responses](#error-responses). |

**Example response** — `200 OK`

```json
[
  {
    "id": 1,
    "userId": 1,
    "firstName": "Guillermo",
    "lastName": "Quispe",
    "fullName": "Guillermo Quispe",
    "email": "guillermo@sumaqagro.pe",
    "phoneNumber": "+51 987 654 321",
    "photoUrl": "https://cdn.sumaqagro.pe/photos/1.png",
    "preferredLanguage": "ES",
    "dni": "45678912",
    "sector": "El Mirador"
  }
]
```

<a id="op-getprofilebyid"></a>
#### `GET /api/v1/profiles/{profileId}`

Get profile by ID.

Retrieves a user profile by its unique identifier.

**Access** — Bearer token.

| Parameter | In | Required | Type | Description |
| --- | --- | --- | --- | --- |
| `profileId` | path | Yes | integer (int64) | Profile unique identifier |

**Example request**

```http
GET /api/v1/profiles/1
Authorization: Bearer <access-token>
```

| Status | Meaning | Response |
| --- | --- | --- |
| `200` | Profile found | `application/json` · [ProfileResponse](#resource-profileresponse) |
| `400` | Invalid profile id | See [error responses](#error-responses). |
| `404` | Profile not found | See [error responses](#error-responses). |

**Example response** — `200 OK`

```json
{
  "id": 1,
  "userId": 1,
  "firstName": "Guillermo",
  "lastName": "Quispe",
  "fullName": "Guillermo Quispe",
  "email": "guillermo@sumaqagro.pe",
  "phoneNumber": "+51 987 654 321",
  "photoUrl": "https://cdn.sumaqagro.pe/photos/1.png",
  "preferredLanguage": "ES",
  "dni": "45678912",
  "sector": "El Mirador"
}
```

<a id="op-updateprofile"></a>
#### `PATCH /api/v1/profiles/{profileId}`

Update profile.

Updates name, phone, photo and language of a profile (US-16). photoUrl and preferredLanguage are optional: when they are missing the current values are kept. The email belongs to IAM and is not changed here.

**Access** — Bearer token.

| Parameter | In | Required | Type | Description |
| --- | --- | --- | --- | --- |
| `profileId` | path | Yes | integer (int64) | Profile unique identifier |

**Request body** — `application/json`, [UpdateProfileRequest](#resource-updateprofilerequest) (required).

**Example request**

```http
PATCH /api/v1/profiles/1
Authorization: Bearer <access-token>
Content-Type: application/json

{
  "firstName": "Guillermo",
  "lastName": "Quispe",
  "phoneNumber": "+51 987 654 321",
  "preferredLanguage": "ES"
}
```

| Status | Meaning | Response |
| --- | --- | --- |
| `200` | Profile updated | `application/json` · [ProfileResponse](#resource-profileresponse) |
| `400` | Invalid input data | See [error responses](#error-responses). |
| `403` | The profile belongs to another user | See [error responses](#error-responses). |
| `404` | Profile not found | See [error responses](#error-responses). |

**Example response** — `200 OK`

```json
{
  "id": 1,
  "userId": 1,
  "firstName": "Guillermo",
  "lastName": "Quispe",
  "fullName": "Guillermo Quispe",
  "email": "guillermo@sumaqagro.pe",
  "phoneNumber": "+51 987 654 321",
  "photoUrl": "https://cdn.sumaqagro.pe/photos/1.png",
  "preferredLanguage": "ES",
  "dni": "45678912",
  "sector": "El Mirador"
}
```

### Subscriptions and Payments

<a id="op-receive"></a>
#### `POST /api/v1/payment-notifications`

Mercado Pago payment notification (webhook).

This callback acknowledges the notification. The service fetches the payment from Mercado Pago before changing a subscription.

**Access** — Public.

| Parameter | In | Required | Type | Description |
| --- | --- | --- | --- | --- |
| `type` | query | No | string | Type. |
| `topic` | query | No | string | Topic. |
| `data.id` | query | No | string | Data.id. |
| `id` | query | No | string | Id. |

**Request body** — `application/json`, JSON key–value object (optional).

**Example request**

```http
POST /api/v1/payment-notifications
Content-Type: application/json

{
  "type": "payment",
  "data": {
    "id": "123456789"
  }
}
```

| Status | Meaning | Response |
| --- | --- | --- |
| `200` | Notification received | Empty body. |

<a id="op-getallplans"></a>
#### `GET /api/v1/plans`

Get the subscription plans.

Returns the catalog: Semilla for independent farmers, Cooperativa Pro for cooperatives and Asesor Tecnico for agronomists, with their monthly and annual prices and quotas.

**Access** — Bearer token.

**Example request**

```http
GET /api/v1/plans
Authorization: Bearer <access-token>
```

| Status | Meaning | Response |
| --- | --- | --- |
| `200` | Plans retrieved | `application/json` · array of [PlanResource](#resource-planresource) |

**Example response** — `200 OK`

```json
[
  {
    "code": "SEED",
    "monthlyPrice": 1.0,
    "annualPrice": 1.0,
    "currency": "PEN",
    "registeredPlotLimit": 1,
    "producerLimit": 1,
    "supervisedPlotLimit": 1
  }
]
```

<a id="op-getmysubscription"></a>
#### `GET /api/v1/subscriptions/me`

Get my subscription.

Returns the subscription of the authenticated account, or 204 when it has none yet.

**Access** — Bearer token.

**Example request**

```http
GET /api/v1/subscriptions/me
Authorization: Bearer <access-token>
```

| Status | Meaning | Response |
| --- | --- | --- |
| `200` | Subscription found | `application/json` · [SubscriptionResource](#resource-subscriptionresource) |
| `204` | The account has no subscription yet | Empty body. |

**Example response** — `200 OK`

```json
{
  "id": 1,
  "planCode": "SEED",
  "billingCycle": "MONTHLY",
  "status": "ACTIVE",
  "startDate": "2026-11-20",
  "endDate": "2026-11-20"
}
```

<a id="op-cancelmysubscription"></a>
#### `POST /api/v1/subscriptions/me/cancellation`

Cancel the renewal of my subscription.

The access is kept until the end of the paid period.

**Access** — Bearer token.

**Example request**

```http
POST /api/v1/subscriptions/me/cancellation
Authorization: Bearer <access-token>
```

| Status | Meaning | Response |
| --- | --- | --- |
| `200` | Renewal cancelled | `application/json` · [SubscriptionResource](#resource-subscriptionresource) |
| `404` | The account has no subscription | See [error responses](#error-responses). |

**Example response** — `200 OK`

```json
{
  "id": 1,
  "planCode": "SEED",
  "billingCycle": "MONTHLY",
  "status": "ACTIVE",
  "startDate": "2026-11-20",
  "endDate": "2026-11-20"
}
```

<a id="op-startpaymentcheckout"></a>
#### `POST /api/v1/subscriptions/me/checkout-sessions`

Start paying a plan with Mercado Pago.

Records a pending payment and creates a Mercado Pago Checkout Pro preference. Redirect the producer to checkoutUrl; with test credentials pay with the test buyer account.

Use the returned checkout URL to send the user to Mercado Pago.

**Access** — Bearer token.

**Request body** — `application/json`, [StartPaymentCheckoutRequest](#resource-startpaymentcheckoutrequest) (required).

**Example request**

```http
POST /api/v1/subscriptions/me/checkout-sessions
Authorization: Bearer <access-token>
Content-Type: application/json

{
  "planCode": "SEED",
  "billingCycle": "MONTHLY"
}
```

| Status | Meaning | Response |
| --- | --- | --- |
| `201` | Checkout created | `application/json` · [PaymentCheckoutResponse](#resource-paymentcheckoutresponse) |
| `403` | The plan does not match the role of the producer | See [error responses](#error-responses). |
| `409` | The plan does not match the existing subscription | See [error responses](#error-responses). |
| `500` | Mercado Pago is not configured or not available | See [error responses](#error-responses). |

**Example response** — `201 Created`

```json
{
  "reference": "mp-3f1c...",
  "amount": 29.9,
  "currency": "PEN",
  "checkoutUrl": "https://example.com/resource",
  "sandboxCheckoutUrl": "https://example.com/resource"
}
```

<a id="op-confirmpayment"></a>
#### `POST /api/v1/subscriptions/me/payment-confirmations`

Confirm a Mercado Pago payment.

Send the payment_id that Mercado Pago adds to the return URL. The back reads the payment from Mercado Pago, checks that it is yours and that the amount matches, and activates or renews the subscription when it is approved. Confirming twice changes nothing.

**Access** — Bearer token.

**Request body** — `application/json`, [ConfirmPaymentRequest](#resource-confirmpaymentrequest) (required).

**Example request**

```http
POST /api/v1/subscriptions/me/payment-confirmations
Authorization: Bearer <access-token>
Content-Type: application/json

{
  "paymentId": "1325897766"
}
```

| Status | Meaning | Response |
| --- | --- | --- |
| `200` | Payment with its outcome (COMPLETED, REJECTED or PENDING) | `application/json` · [PaymentResource](#resource-paymentresource) |
| `404` | Payment not found or not yours | See [error responses](#error-responses). |
| `409` | The charged amount does not match the plan | See [error responses](#error-responses). |

**Example response** — `200 OK`

```json
{
  "reference": "mp-123e4567-e89b-12d3-a456-426614174000",
  "subscriptionId": 1,
  "planCode": "SEED",
  "billingCycle": "MONTHLY",
  "amount": 1.0,
  "currency": "PEN",
  "status": "ACTIVE",
  "attemptedAt": "2026-11-20T15:00:00Z"
}
```

<a id="op-reconcilepayment"></a>
#### `POST /api/v1/subscriptions/me/payment-reconciliations`

Reconcile a checkout against Mercado Pago.

Reads the payment of the checkout reference from Mercado Pago and activates the subscription after verifying ownership, amount and currency.

**Access** — Bearer token.

**Request body** — `application/json`, [ReconcileCheckoutResource](#resource-reconcilecheckoutresource) (required).

**Example request**

```http
POST /api/v1/subscriptions/me/payment-reconciliations
Authorization: Bearer <access-token>
Content-Type: application/json

{
  "reference": "mp-123e4567-e89b-12d3-a456-426614174000"
}
```

| Status | Meaning | Response |
| --- | --- | --- |
| `200` | Payment with its outcome | `application/json` · [PaymentResource](#resource-paymentresource) |
| `404` | Checkout not found or not yours | See [error responses](#error-responses). |
| `409` | The charged amount does not match the plan | See [error responses](#error-responses). |

**Example response** — `200 OK`

```json
{
  "reference": "mp-123e4567-e89b-12d3-a456-426614174000",
  "subscriptionId": 1,
  "planCode": "SEED",
  "billingCycle": "MONTHLY",
  "amount": 1.0,
  "currency": "PEN",
  "status": "ACTIVE",
  "attemptedAt": "2026-11-20T15:00:00Z"
}
```

<a id="op-getmypayments"></a>
#### `GET /api/v1/subscriptions/me/payments`

Get my payments.

Payment history of the authenticated account, newest first.

**Access** — Bearer token.

**Example request**

```http
GET /api/v1/subscriptions/me/payments
Authorization: Bearer <access-token>
```

| Status | Meaning | Response |
| --- | --- | --- |
| `200` | Payments retrieved | `application/json` · array of [PaymentResource](#resource-paymentresource) |

**Example response** — `200 OK`

```json
[
  {
    "reference": "mp-123e4567-e89b-12d3-a456-426614174000",
    "subscriptionId": 1,
    "planCode": "SEED",
    "billingCycle": "MONTHLY",
    "amount": 1.0,
    "currency": "PEN",
    "status": "ACTIVE",
    "attemptedAt": "2026-11-20T15:00:00Z"
  }
]
```

<a id="op-createsimulatedpayment"></a>
#### `POST /api/v1/subscriptions/me/simulated-payments`

Pay a plan with the demo checkout.

simulatedOutcome chooses a completed or rejected payment.

Available only when `subscriptions.demo-payments.enabled=true`, including the default development profile.

**Access** — Bearer token.

**Request body** — `application/json`, [CheckoutResource](#resource-checkoutresource) (required).

**Example request**

```http
POST /api/v1/subscriptions/me/simulated-payments
Authorization: Bearer <access-token>
Content-Type: application/json

{
  "planCode": "SEED",
  "billingCycle": "MONTHLY",
  "simulatedOutcome": "PENDING"
}
```

| Status | Meaning | Response |
| --- | --- | --- |
| `201` | Payment recorded | `application/json` · [PaymentResource](#resource-paymentresource) |
| `400` | Invalid simulated outcome | See [error responses](#error-responses). |
| `403` | The plan does not match the role of the account | See [error responses](#error-responses). |

**Example response** — `201 Created`

```json
{
  "reference": "mp-123e4567-e89b-12d3-a456-426614174000",
  "subscriptionId": 1,
  "planCode": "SEED",
  "billingCycle": "MONTHLY",
  "amount": 1.0,
  "currency": "PEN",
  "status": "ACTIVE",
  "attemptedAt": "2026-11-20T15:00:00Z"
}
```

### Farming

<a id="op-getcampaignledgerbyid"></a>
#### `GET /api/v1/campaign-ledgers/{campaignLedgerId}`

Get a campaign ledger by ID.

Retrieves a cost ledger with its expenses, total investment and breakeven price.

**Access** — Bearer token.

| Parameter | In | Required | Type | Description |
| --- | --- | --- | --- | --- |
| `campaignLedgerId` | path | Yes | integer (int64) | Unique campaign ledger identifier |

**Example request**

```http
GET /api/v1/campaign-ledgers/1
Authorization: Bearer <access-token>
```

| Status | Meaning | Response |
| --- | --- | --- |
| `200` | Campaign ledger found | `application/json` · [CampaignLedgerResponse](#resource-campaignledgerresponse) |
| `404` | Campaign ledger not found | See [error responses](#error-responses). |

**Example response** — `200 OK`

```json
{
  "id": 1,
  "cropCampaignId": 1,
  "yieldUnit": "QUINTAL",
  "expectedYield": 120,
  "actualYield": 110,
  "frozen": false,
  "currency": "PEN",
  "totalInvestment": 4500.0,
  "breakevenPrice": 37.5,
  "entries": [
    {
      "id": 1,
      "category": "INPUTS",
      "description": "Urea",
      "quantity": 10,
      "unitPrice": 95.5,
      "total": 955.0,
      "expenseDate": "2026-11-20",
      "notes": "Example entry for the current campaign.",
      "clientSyncId": "a1b2c3"
    }
  ]
}
```

<a id="op-recordexpense"></a>
#### `POST /api/v1/campaign-ledgers/{campaignLedgerId}/expenses`

Record a campaign expense.

Use INPUTS, LABOR or FREIGHT as category and supply the corresponding fields.

For `INPUTS` send `inputName`, `quantity` and `unitPrice`. For `LABOR` send `activity`, `workers`, `days` and `dailyWage`. For `FREIGHT` send `route` and `cost`. Reuse `clientSyncId` when retrying an offline expense.

**Access** — Bearer token.

| Parameter | In | Required | Type | Description |
| --- | --- | --- | --- | --- |
| `campaignLedgerId` | path | Yes | integer (int64) | Campaign ledger id. |

**Request body** — `application/json`, [RecordExpenseResource](#resource-recordexpenseresource) (required).

**Example request**

```http
POST /api/v1/campaign-ledgers/1/expenses
Authorization: Bearer <access-token>
Content-Type: application/json

{
  "category": "INPUTS",
  "expenseDate": "2026-11-20",
  "clientSyncId": "expense-demo-001",
  "inputName": "Urea",
  "quantity": 10,
  "unitPrice": 9.5
}
```

| Status | Meaning | Response |
| --- | --- | --- |
| `201` | Expense recorded | `application/json` · [CampaignLedgerResponse](#resource-campaignledgerresponse) |
| `400` | Invalid expense data | See [error responses](#error-responses). |
| `404` | Campaign ledger not found | See [error responses](#error-responses). |
| `409` | The campaign is finished | See [error responses](#error-responses). |

**Example response** — `201 Created`

```json
{
  "id": 1,
  "cropCampaignId": 1,
  "yieldUnit": "QUINTAL",
  "expectedYield": 120,
  "actualYield": 110,
  "frozen": false,
  "currency": "PEN",
  "totalInvestment": 4500.0,
  "breakevenPrice": 37.5,
  "entries": [
    {
      "id": 1,
      "category": "INPUTS",
      "description": "Urea",
      "quantity": 10,
      "unitPrice": 95.5,
      "total": 955.0,
      "expenseDate": "2026-11-20",
      "notes": "Example entry for the current campaign.",
      "clientSyncId": "a1b2c3"
    }
  ]
}
```

Additional request bodies for the same route.

```json
{
  "category": "LABOR",
  "expenseDate": "2026-11-20",
  "activity": "Hilling",
  "workers": 4,
  "days": 2,
  "dailyWage": 50
}
```

```json
{
  "category": "FREIGHT",
  "expenseDate": "2026-11-20",
  "route": "Plot to collection center",
  "cost": 150
}
```

<a id="op-legacyexpensefreight"></a>
#### `POST /api/v1/campaign-ledgers/{campaignLedgerId}/expenses/freight`

Record a legacy freight expense.

Compatibility route. Use the unified expense route with the matching category in new integrations.

**Access** — Bearer token.

| Parameter | In | Required | Type | Description |
| --- | --- | --- | --- | --- |
| `campaignLedgerId` | path | Yes | integer (int64) | Campaign ledger id. |

**Request body** — `application/json`, [RecordFieldFreightExpenseRequest](#resource-recordfieldfreightexpenserequest) (required).

**Example request**

```http
POST /api/v1/campaign-ledgers/1/expenses/freight
Authorization: Bearer <access-token>
Content-Type: application/json

{
  "route": "Plot to collection center",
  "cost": 150,
  "expenseDate": "2026-11-20",
  "clientSyncId": "expense-demo-001"
}
```

| Status | Meaning | Response |
| --- | --- | --- |
| `201` | Created | `application/json` · [CampaignLedgerResponse](#resource-campaignledgerresponse) |
| `400` | Invalid request data | See [error responses](#error-responses). |
| `404` | Resource not found | See [error responses](#error-responses). |
| `409` | Operation conflicts with the current resource state | See [error responses](#error-responses). |

**Example response** — `201 Created`

```json
{
  "id": 1,
  "cropCampaignId": 1,
  "yieldUnit": "QUINTAL",
  "expectedYield": 120,
  "actualYield": 110,
  "frozen": false,
  "currency": "PEN",
  "totalInvestment": 4500.0,
  "breakevenPrice": 37.5,
  "entries": [
    {
      "id": 1,
      "category": "INPUTS",
      "description": "Urea",
      "quantity": 10,
      "unitPrice": 95.5,
      "total": 955.0,
      "expenseDate": "2026-11-20",
      "notes": "Example entry for the current campaign.",
      "clientSyncId": "a1b2c3"
    }
  ]
}
```

<a id="op-legacyexpenseinputs"></a>
#### `POST /api/v1/campaign-ledgers/{campaignLedgerId}/expenses/inputs`

Record a legacy inputs expense.

Compatibility route. Use the unified expense route with the matching category in new integrations.

**Access** — Bearer token.

| Parameter | In | Required | Type | Description |
| --- | --- | --- | --- | --- |
| `campaignLedgerId` | path | Yes | integer (int64) | Campaign ledger id. |

**Request body** — `application/json`, [RecordInputExpenseRequest](#resource-recordinputexpenserequest) (required).

**Example request**

```http
POST /api/v1/campaign-ledgers/1/expenses/inputs
Authorization: Bearer <access-token>
Content-Type: application/json

{
  "inputName": "Urea",
  "quantity": 10,
  "unitPrice": 95.5,
  "expenseDate": "2026-11-20",
  "clientSyncId": "expense-demo-001"
}
```

| Status | Meaning | Response |
| --- | --- | --- |
| `201` | Created | `application/json` · [CampaignLedgerResponse](#resource-campaignledgerresponse) |
| `400` | Invalid request data | See [error responses](#error-responses). |
| `404` | Resource not found | See [error responses](#error-responses). |
| `409` | Operation conflicts with the current resource state | See [error responses](#error-responses). |

**Example response** — `201 Created`

```json
{
  "id": 1,
  "cropCampaignId": 1,
  "yieldUnit": "QUINTAL",
  "expectedYield": 120,
  "actualYield": 110,
  "frozen": false,
  "currency": "PEN",
  "totalInvestment": 4500.0,
  "breakevenPrice": 37.5,
  "entries": [
    {
      "id": 1,
      "category": "INPUTS",
      "description": "Urea",
      "quantity": 10,
      "unitPrice": 95.5,
      "total": 955.0,
      "expenseDate": "2026-11-20",
      "notes": "Example entry for the current campaign.",
      "clientSyncId": "a1b2c3"
    }
  ]
}
```

<a id="op-legacyexpenselabor"></a>
#### `POST /api/v1/campaign-ledgers/{campaignLedgerId}/expenses/labor`

Record a legacy labor expense.

Compatibility route. Use the unified expense route with the matching category in new integrations.

**Access** — Bearer token.

| Parameter | In | Required | Type | Description |
| --- | --- | --- | --- | --- |
| `campaignLedgerId` | path | Yes | integer (int64) | Campaign ledger id. |

**Request body** — `application/json`, [RecordDailyLaborExpenseRequest](#resource-recorddailylaborexpenserequest) (required).

**Example request**

```http
POST /api/v1/campaign-ledgers/1/expenses/labor
Authorization: Bearer <access-token>
Content-Type: application/json

{
  "activity": "Hilling",
  "workers": 4,
  "days": 2,
  "dailyWage": 50,
  "expenseDate": "2026-11-20",
  "clientSyncId": "expense-demo-001"
}
```

| Status | Meaning | Response |
| --- | --- | --- |
| `201` | Created | `application/json` · [CampaignLedgerResponse](#resource-campaignledgerresponse) |
| `400` | Invalid request data | See [error responses](#error-responses). |
| `404` | Resource not found | See [error responses](#error-responses). |
| `409` | Operation conflicts with the current resource state | See [error responses](#error-responses). |

**Example response** — `201 Created`

```json
{
  "id": 1,
  "cropCampaignId": 1,
  "yieldUnit": "QUINTAL",
  "expectedYield": 120,
  "actualYield": 110,
  "frozen": false,
  "currency": "PEN",
  "totalInvestment": 4500.0,
  "breakevenPrice": 37.5,
  "entries": [
    {
      "id": 1,
      "category": "INPUTS",
      "description": "Urea",
      "quantity": 10,
      "unitPrice": 95.5,
      "total": 955.0,
      "expenseDate": "2026-11-20",
      "notes": "Example entry for the current campaign.",
      "clientSyncId": "a1b2c3"
    }
  ]
}
```

<a id="op-estimatecampaignyield"></a>
#### `PUT /api/v1/campaign-ledgers/{campaignLedgerId}/yield-estimate`

Record the yield of a campaign.

Replaces the expected and actual yield. They are used to compute the breakeven price.

**Access** — Bearer token.

| Parameter | In | Required | Type | Description |
| --- | --- | --- | --- | --- |
| `campaignLedgerId` | path | Yes | integer (int64) | Unique campaign ledger identifier |

**Request body** — `application/json`, [EstimateCampaignYieldRequest](#resource-estimatecampaignyieldrequest) (required).

**Example request**

```http
PUT /api/v1/campaign-ledgers/1/yield-estimate
Authorization: Bearer <access-token>
Content-Type: application/json

{
  "expectedYield": 120,
  "actualYield": 110
}
```

| Status | Meaning | Response |
| --- | --- | --- |
| `200` | Yield recorded | `application/json` · [CampaignLedgerResponse](#resource-campaignledgerresponse) |
| `400` | Invalid yield | See [error responses](#error-responses). |
| `404` | Campaign ledger not found | See [error responses](#error-responses). |
| `409` | Conflict - The campaign is finished | See [error responses](#error-responses). |

**Example response** — `200 OK`

```json
{
  "id": 1,
  "cropCampaignId": 1,
  "yieldUnit": "QUINTAL",
  "expectedYield": 120,
  "actualYield": 110,
  "frozen": false,
  "currency": "PEN",
  "totalInvestment": 4500.0,
  "breakevenPrice": 37.5,
  "entries": [
    {
      "id": 1,
      "category": "INPUTS",
      "description": "Urea",
      "quantity": 10,
      "unitPrice": 95.5,
      "total": 955.0,
      "expenseDate": "2026-11-20",
      "notes": "Example entry for the current campaign.",
      "clientSyncId": "a1b2c3"
    }
  ]
}
```

<a id="op-startcropcampaign"></a>
#### `POST /api/v1/crop-campaigns`

Start a crop campaign.

Starts a crop campaign on a field plot. A plot can only have one campaign in progress.

**Access** — Bearer token.

**Request body** — `application/json`, [StartCropCampaignRequest](#resource-startcropcampaignrequest) (required).

**Example request**

```http
POST /api/v1/crop-campaigns
Authorization: Bearer <access-token>
Content-Type: application/json

{
  "fieldPlotId": 1,
  "season": "2026-I",
  "cropType": "ANDEAN_POTATO",
  "seedVariety": "Yungay",
  "customSeedVariety": false,
  "sowingDate": "2026-10-15"
}
```

| Status | Meaning | Response |
| --- | --- | --- |
| `201` | Crop campaign started | `application/json` · [CropCampaignResponse](#resource-cropcampaignresponse) |
| `400` | Invalid campaign data | See [error responses](#error-responses). |
| `404` | Field plot not found | See [error responses](#error-responses). |
| `409` | Conflict - The plot already has a campaign in progress | See [error responses](#error-responses). |

**Example response** — `201 Created`

```json
{
  "id": 1,
  "fieldPlotId": 1,
  "season": "2026-I",
  "cropType": "ANDEAN_POTATO",
  "seedVariety": "Yungay",
  "customSeedVariety": false,
  "sowingDate": "2026-10-15",
  "status": "IN_PROGRESS"
}
```

<a id="op-getcropcampaignbyid"></a>
#### `GET /api/v1/crop-campaigns/{cropCampaignId}`

Get a crop campaign by ID.

Retrieves a crop campaign by its unique identifier.

**Access** — Bearer token.

| Parameter | In | Required | Type | Description |
| --- | --- | --- | --- | --- |
| `cropCampaignId` | path | Yes | integer (int64) | Unique crop campaign identifier |

**Example request**

```http
GET /api/v1/crop-campaigns/1
Authorization: Bearer <access-token>
```

| Status | Meaning | Response |
| --- | --- | --- |
| `200` | Crop campaign found | `application/json` · [CropCampaignResponse](#resource-cropcampaignresponse) |
| `404` | Crop campaign not found | See [error responses](#error-responses). |

**Example response** — `200 OK`

```json
{
  "id": 1,
  "fieldPlotId": 1,
  "season": "2026-I",
  "cropType": "ANDEAN_POTATO",
  "seedVariety": "Yungay",
  "customSeedVariety": false,
  "sowingDate": "2026-10-15",
  "status": "IN_PROGRESS"
}
```

<a id="op-updatecropcampaign"></a>
#### `PATCH /api/v1/crop-campaigns/{cropCampaignId}`

Update a crop campaign.

Changes the crop type, the seed variety or the sowing date of a campaign in progress. Only the fields that are sent change.

**Access** — Bearer token.

| Parameter | In | Required | Type | Description |
| --- | --- | --- | --- | --- |
| `cropCampaignId` | path | Yes | integer (int64) | Unique crop campaign identifier |

**Request body** — `application/json`, [UpdateCropCampaignRequest](#resource-updatecropcampaignrequest) (required).

**Example request**

```http
PATCH /api/v1/crop-campaigns/1
Authorization: Bearer <access-token>
Content-Type: application/json

{
  "cropType": "SPECIALTY_COFFEE",
  "seedVariety": "Caturra",
  "customSeedVariety": false,
  "sowingDate": "2026-10-20"
}
```

| Status | Meaning | Response |
| --- | --- | --- |
| `200` | Crop campaign updated | `application/json` · [CropCampaignResponse](#resource-cropcampaignresponse) |
| `400` | Invalid data or no field to change | See [error responses](#error-responses). |
| `404` | Crop campaign not found | See [error responses](#error-responses). |
| `409` | Conflict - The campaign is finished | See [error responses](#error-responses). |

**Example response** — `200 OK`

```json
{
  "id": 1,
  "fieldPlotId": 1,
  "season": "2026-I",
  "cropType": "ANDEAN_POTATO",
  "seedVariety": "Yungay",
  "customSeedVariety": false,
  "sowingDate": "2026-10-15",
  "status": "IN_PROGRESS"
}
```

<a id="op-getcampaignledgerbycropcampaignid"></a>
#### `GET /api/v1/crop-campaigns/{cropCampaignId}/campaign-ledger`

Get the campaign ledger of a crop campaign.

Retrieves the cost ledger that was opened when the crop campaign started.

**Access** — Bearer token.

| Parameter | In | Required | Type | Description |
| --- | --- | --- | --- | --- |
| `cropCampaignId` | path | Yes | integer (int64) | Unique crop campaign identifier |

**Example request**

```http
GET /api/v1/crop-campaigns/1/campaign-ledger
Authorization: Bearer <access-token>
```

| Status | Meaning | Response |
| --- | --- | --- |
| `200` | Campaign ledger found | `application/json` · [CampaignLedgerResponse](#resource-campaignledgerresponse) |
| `404` | The crop campaign has no ledger | See [error responses](#error-responses). |

**Example response** — `200 OK`

```json
{
  "id": 1,
  "cropCampaignId": 1,
  "yieldUnit": "QUINTAL",
  "expectedYield": 120,
  "actualYield": 110,
  "frozen": false,
  "currency": "PEN",
  "totalInvestment": 4500.0,
  "breakevenPrice": 37.5,
  "entries": [
    {
      "id": 1,
      "category": "INPUTS",
      "description": "Urea",
      "quantity": 10,
      "unitPrice": 95.5,
      "total": 955.0,
      "expenseDate": "2026-11-20",
      "notes": "Example entry for the current campaign.",
      "clientSyncId": "a1b2c3"
    }
  ]
}
```

<a id="op-closecropcampaign"></a>
#### `POST /api/v1/crop-campaigns/{cropCampaignId}/closures`

Close a crop campaign.

Finishes a campaign in progress. After this it accepts no more changes.

**Access** — Bearer token.

| Parameter | In | Required | Type | Description |
| --- | --- | --- | --- | --- |
| `cropCampaignId` | path | Yes | integer (int64) | Unique crop campaign identifier |

**Example request**

```http
POST /api/v1/crop-campaigns/1/closures
Authorization: Bearer <access-token>
```

| Status | Meaning | Response |
| --- | --- | --- |
| `200` | Crop campaign closed | `application/json` · [MessageResource](#resource-messageresource) |
| `404` | Crop campaign not found | See [error responses](#error-responses). |
| `409` | Conflict - The campaign is already finished | See [error responses](#error-responses). |

**Example response** — `200 OK`

```json
{
  "message": "Campaign closed successfully."
}
```

<a id="op-getfieldplotsbyowneruserid"></a>
#### `GET /api/v1/field-plots`

Get the field plots of a producer.

Retrieves every plot owned by a producer.

**Access** — Bearer token.

| Parameter | In | Required | Type | Description |
| --- | --- | --- | --- | --- |
| `ownerUserId` | query | Yes | integer (int64) | Identifier of the producer that owns the plots |

**Example request**

```http
GET /api/v1/field-plots?ownerUserId=1
Authorization: Bearer <access-token>
```

| Status | Meaning | Response |
| --- | --- | --- |
| `200` | Field plots retrieved successfully | `application/json` · array of [FieldPlotResponse](#resource-fieldplotresponse) |
| `400` | Missing or invalid owner user ID | See [error responses](#error-responses). |

**Example response** — `200 OK`

```json
[
  {
    "id": 1,
    "ownerUserId": 1,
    "name": "Parcela Apurímac",
    "region": "Apurímac",
    "status": "ACTIVE_MONITORING",
    "areaHectares": 2.5,
    "agroMonitoringPolygonId": "5aaa8052cbbbb5000b73ff66",
    "boundary": [
      {
        "latitude": -13.6339,
        "longitude": -72.8814
      }
    ],
    "soilBaseline": {
      "ph": 6.5,
      "texture": "LOAMY",
      "organicMatterPercentage": 3.2,
      "recordedAt": "2026-10-01"
    },
    "cooperativeId": 1,
    "cooperativeMemberId": 1
  }
]
```

<a id="op-registerfieldplot"></a>
#### `POST /api/v1/field-plots`

Register a field plot.

Registers a plot for the authenticated producer, or for a member of the cooperative of the authenticated director. The plot quota of the current subscription is checked.

**Access** — Bearer token.

**Request body** — `application/json`, [RegisterFieldPlotRequest](#resource-registerfieldplotrequest) (required).

**Example request**

```http
POST /api/v1/field-plots
Authorization: Bearer <access-token>
Content-Type: application/json

{
  "ownerUserId": 1,
  "name": "Parcela El Mirador",
  "region": "Junín",
  "areaHectares": 2.5
}
```

| Status | Meaning | Response |
| --- | --- | --- |
| `201` | Field plot registered | `application/json` · [FieldPlotResponse](#resource-fieldplotresponse) |
| `400` | Invalid plot data | See [error responses](#error-responses). |
| `401` | Unauthorized - JWT token required | See [error responses](#error-responses). |
| `403` | Forbidden - Role or owner does not match | See [error responses](#error-responses). |
| `404` | Cooperative member not found | See [error responses](#error-responses). |
| `409` | Conflict - The producer already has a plot with this name | See [error responses](#error-responses). |
| `422` | No current subscription or plot quota reached | See [error responses](#error-responses). |

**Example response** — `201 Created`

```json
{
  "id": 1,
  "ownerUserId": 1,
  "name": "Parcela Apurímac",
  "region": "Apurímac",
  "status": "ACTIVE_MONITORING",
  "areaHectares": 2.5,
  "agroMonitoringPolygonId": "5aaa8052cbbbb5000b73ff66",
  "boundary": [
    {
      "latitude": -13.6339,
      "longitude": -72.8814
    }
  ],
  "soilBaseline": {
    "ph": 6.5,
    "texture": "LOAMY",
    "organicMatterPercentage": 3.2,
    "recordedAt": "2026-10-01"
  },
  "cooperativeId": 1,
  "cooperativeMemberId": 1
}
```

<a id="op-getfieldplotbyid"></a>
#### `GET /api/v1/field-plots/{fieldPlotId}`

Get a field plot by ID.

Retrieves a field plot by its unique identifier.

**Access** — Bearer token.

| Parameter | In | Required | Type | Description |
| --- | --- | --- | --- | --- |
| `fieldPlotId` | path | Yes | integer (int64) | Unique field plot identifier |

**Example request**

```http
GET /api/v1/field-plots/1
Authorization: Bearer <access-token>
```

| Status | Meaning | Response |
| --- | --- | --- |
| `200` | Field plot found | `application/json` · [FieldPlotResponse](#resource-fieldplotresponse) |
| `404` | Field plot not found | See [error responses](#error-responses). |

**Example response** — `200 OK`

```json
{
  "id": 1,
  "ownerUserId": 1,
  "name": "Parcela Apurímac",
  "region": "Apurímac",
  "status": "ACTIVE_MONITORING",
  "areaHectares": 2.5,
  "agroMonitoringPolygonId": "5aaa8052cbbbb5000b73ff66",
  "boundary": [
    {
      "latitude": -13.6339,
      "longitude": -72.8814
    }
  ],
  "soilBaseline": {
    "ph": 6.5,
    "texture": "LOAMY",
    "organicMatterPercentage": 3.2,
    "recordedAt": "2026-10-01"
  },
  "cooperativeId": 1,
  "cooperativeMemberId": 1
}
```

<a id="op-getcropcampaignsbyfieldplotid"></a>
#### `GET /api/v1/field-plots/{fieldPlotId}/crop-campaigns`

Get the crop campaigns of a field plot.

Retrieves every crop campaign, in progress or finished, of a field plot.

**Access** — Bearer token.

| Parameter | In | Required | Type | Description |
| --- | --- | --- | --- | --- |
| `fieldPlotId` | path | Yes | integer (int64) | Unique field plot identifier |

**Example request**

```http
GET /api/v1/field-plots/1/crop-campaigns
Authorization: Bearer <access-token>
```

| Status | Meaning | Response |
| --- | --- | --- |
| `200` | Crop campaigns retrieved successfully | `application/json` · array of [CropCampaignResponse](#resource-cropcampaignresponse) |

**Example response** — `200 OK`

```json
[
  {
    "id": 1,
    "fieldPlotId": 1,
    "season": "2026-I",
    "cropType": "ANDEAN_POTATO",
    "seedVariety": "Yungay",
    "customSeedVariety": false,
    "sowingDate": "2026-10-15",
    "status": "IN_PROGRESS"
  }
]
```

<a id="op-delineateboundary"></a>
#### `PUT /api/v1/field-plots/{fieldPlotId}/polygon`

Delineate the polygon of a field plot.

Draws or redraws the GPS polygon of the plot, calculates its area in hectares and registers it in AgroMonitoring for satellite monitoring.

**Access** — Bearer token.

| Parameter | In | Required | Type | Description |
| --- | --- | --- | --- | --- |
| `fieldPlotId` | path | Yes | integer (int64) | Unique field plot identifier |

**Request body** — `application/json`, [DelineatePlotBoundaryRequest](#resource-delineateplotboundaryrequest) (required).

**Example request**

```http
PUT /api/v1/field-plots/1/polygon
Authorization: Bearer <access-token>
Content-Type: application/json

{
  "coordinates": [
    {
      "latitude": -12.08,
      "longitude": -75.2
    },
    {
      "latitude": -12.081,
      "longitude": -75.2
    },
    {
      "latitude": -12.08,
      "longitude": -75.201
    }
  ]
}
```

| Status | Meaning | Response |
| --- | --- | --- |
| `200` | Polygon delineated | `application/json` · [FieldPlotResponse](#resource-fieldplotresponse) |
| `400` | Invalid polygon: fewer than 3 points, crossed edges or area out of range | See [error responses](#error-responses). |
| `404` | Field plot not found | See [error responses](#error-responses). |

**Example response** — `200 OK`

```json
{
  "id": 1,
  "ownerUserId": 1,
  "name": "Parcela Apurímac",
  "region": "Apurímac",
  "status": "ACTIVE_MONITORING",
  "areaHectares": 2.5,
  "agroMonitoringPolygonId": "5aaa8052cbbbb5000b73ff66",
  "boundary": [
    {
      "latitude": -13.6339,
      "longitude": -72.8814
    }
  ],
  "soilBaseline": {
    "ph": 6.5,
    "texture": "LOAMY",
    "organicMatterPercentage": 3.2,
    "recordedAt": "2026-10-01"
  },
  "cooperativeId": 1,
  "cooperativeMemberId": 1
}
```

<a id="op-recordsoilbaseline"></a>
#### `PUT /api/v1/field-plots/{fieldPlotId}/soil-baseline`

Record the soil baseline of a field plot.

Records the initial soil analysis of the plot. A new analysis replaces the previous one.

**Access** — Bearer token.

| Parameter | In | Required | Type | Description |
| --- | --- | --- | --- | --- |
| `fieldPlotId` | path | Yes | integer (int64) | Unique field plot identifier |

**Request body** — `application/json`, [SoilBaseline](#resource-soilbaseline) (required).

**Example request**

```http
PUT /api/v1/field-plots/1/soil-baseline
Authorization: Bearer <access-token>
Content-Type: application/json

{
  "ph": 6.5,
  "texture": "LOAMY",
  "organicMatterPercentage": 3.2,
  "recordedAt": "2026-10-01"
}
```

| Status | Meaning | Response |
| --- | --- | --- |
| `200` | Soil baseline recorded | `application/json` · [FieldPlotResponse](#resource-fieldplotresponse) |
| `400` | Invalid soil analysis | See [error responses](#error-responses). |
| `404` | Field plot not found | See [error responses](#error-responses). |

**Example response** — `200 OK`

```json
{
  "id": 1,
  "ownerUserId": 1,
  "name": "Parcela Apurímac",
  "region": "Apurímac",
  "status": "ACTIVE_MONITORING",
  "areaHectares": 2.5,
  "agroMonitoringPolygonId": "5aaa8052cbbbb5000b73ff66",
  "boundary": [
    {
      "latitude": -13.6339,
      "longitude": -72.8814
    }
  ],
  "soilBaseline": {
    "ph": 6.5,
    "texture": "LOAMY",
    "organicMatterPercentage": 3.2,
    "recordedAt": "2026-10-01"
  },
  "cooperativeId": 1,
  "cooperativeMemberId": 1
}
```

### Crop Monitoring and Advisory

<a id="op-getagroclimaticalertsbyregion"></a>
#### `GET /api/v1/agroclimatic-alerts`

Get agroclimatic alerts by region.

**Access** — Bearer token.

| Parameter | In | Required | Type | Description |
| --- | --- | --- | --- | --- |
| `region` | query | Yes | string | Region. |

**Example request**

```http
GET /api/v1/agroclimatic-alerts?region=Jun%C3%ADn
Authorization: Bearer <access-token>
```

| Status | Meaning | Response |
| --- | --- | --- |
| `200` | Agroclimatic alerts retrieved | `application/json` · array of [AgroclimaticAlertResource](#resource-agroclimaticalertresource) |

**Example response** — `200 OK`

```json
[
  {
    "id": 1,
    "title": "Example observation",
    "description": "Example record",
    "severity": "LOW",
    "region": "Junín",
    "issuedAt": "2026-11-20T15:00:00Z",
    "source": "AgroMonitoring"
  }
]
```

<a id="op-getclimateforecastsbyregion"></a>
#### `GET /api/v1/climate-forecasts`

Get climate forecasts by region.

**Access** — Bearer token.

| Parameter | In | Required | Type | Description |
| --- | --- | --- | --- | --- |
| `region` | query | Yes | string | Region. |

**Example request**

```http
GET /api/v1/climate-forecasts?region=Jun%C3%ADn
Authorization: Bearer <access-token>
```

| Status | Meaning | Response |
| --- | --- | --- |
| `200` | Climate forecasts retrieved | `application/json` · array of [ClimateForecastResource](#resource-climateforecastresource) |

**Example response** — `200 OK`

```json
[
  {
    "id": 1,
    "region": "Junín",
    "temperatureCelsius": 1.0,
    "rainChance": 1.0,
    "forecastDate": "2026-11-20T15:00:00Z",
    "source": "AgroMonitoring"
  }
]
```

<a id="op-importclimateforecast"></a>
#### `POST /api/v1/climate-forecasts/imports`

Import the weather forecast of a plot from AgroMonitoring.

Reads the 5-day forecast of the plot polygon, records one climate forecast per day (average temperature and share of 3-hour intervals with rain) and issues frost or water stress alerts for the plot region. Read them with GET /api/v1/agroclimatic-alerts.

**Access** — Bearer token.

**Request body** — `application/json`, [ImportClimateForecastRequest](#resource-importclimateforecastrequest) (required).

**Example request**

```http
POST /api/v1/climate-forecasts/imports
Authorization: Bearer <access-token>
Content-Type: application/json

{
  "plotId": 10
}
```

| Status | Meaning | Response |
| --- | --- | --- |
| `200` | Forecast imported | `application/json` · array of [ClimateForecastResource](#resource-climateforecastresource) |
| `404` | Plot not found, not yours, or no forecast available | See [error responses](#error-responses). |
| `409` | The plot has no monitoring polygon | See [error responses](#error-responses). |

**Example response** — `200 OK`

```json
[
  {
    "id": 1,
    "region": "Junín",
    "temperatureCelsius": 1.0,
    "rainChance": 1.0,
    "forecastDate": "2026-11-20T15:00:00Z",
    "source": "AgroMonitoring"
  }
]
```

<a id="op-getallfieldinspectionsbyplotid"></a>
#### `GET /api/v1/field-inspections`

Get all field inspections by plot ID.

**Access** — Bearer token.

| Parameter | In | Required | Type | Description |
| --- | --- | --- | --- | --- |
| `plotId` | query | Yes | integer (int64) | Plot id. |

**Example request**

```http
GET /api/v1/field-inspections?plotId=1
Authorization: Bearer <access-token>
```

| Status | Meaning | Response |
| --- | --- | --- |
| `200` | Field inspections retrieved | `application/json` · array of [FieldInspectionResource](#resource-fieldinspectionresource) |

**Example response** — `200 OK`

```json
[
  {
    "id": 1,
    "pestReportId": 1,
    "plotId": 1,
    "agronomistId": 1,
    "scheduledAt": "2026-11-20T15:00:00Z",
    "status": "SCHEDULED",
    "findings": "Leaf damage on the northern edge.",
    "completedAt": "2026-11-20T15:00:00Z"
  }
]
```

<a id="op-schedulefieldinspection"></a>
#### `POST /api/v1/field-inspections`

Schedule a field inspection.

**Access** — Bearer token.

**Request body** — `application/json`, [ScheduleFieldInspectionResource](#resource-schedulefieldinspectionresource) (required).

**Example request**

```http
POST /api/v1/field-inspections
Authorization: Bearer <access-token>
Content-Type: application/json

{
  "pestReportId": 1,
  "agronomistId": 1,
  "scheduledAt": "2026-11-20T15:00:00Z"
}
```

| Status | Meaning | Response |
| --- | --- | --- |
| `201` | Inspection scheduled | `application/json` · [FieldInspectionResource](#resource-fieldinspectionresource) |
| `400` | Invalid input data | See [error responses](#error-responses). |
| `404` | Pest report not found | See [error responses](#error-responses). |

**Example response** — `201 Created`

```json
{
  "id": 1,
  "pestReportId": 1,
  "plotId": 1,
  "agronomistId": 1,
  "scheduledAt": "2026-11-20T15:00:00Z",
  "status": "SCHEDULED",
  "findings": "Leaf damage on the northern edge.",
  "completedAt": "2026-11-20T15:00:00Z"
}
```

<a id="op-getfieldinspectionbyid"></a>
#### `GET /api/v1/field-inspections/{fieldInspectionId}`

Get a field inspection by ID.

**Access** — Bearer token.

| Parameter | In | Required | Type | Description |
| --- | --- | --- | --- | --- |
| `fieldInspectionId` | path | Yes | integer (int64) | Field inspection id. |

**Example request**

```http
GET /api/v1/field-inspections/1
Authorization: Bearer <access-token>
```

| Status | Meaning | Response |
| --- | --- | --- |
| `200` | Field inspection found | `application/json` · [FieldInspectionResource](#resource-fieldinspectionresource) |
| `404` | Field inspection not found | See [error responses](#error-responses). |

**Example response** — `200 OK`

```json
{
  "id": 1,
  "pestReportId": 1,
  "plotId": 1,
  "agronomistId": 1,
  "scheduledAt": "2026-11-20T15:00:00Z",
  "status": "SCHEDULED",
  "findings": "Leaf damage on the northern edge.",
  "completedAt": "2026-11-20T15:00:00Z"
}
```

<a id="op-completefieldinspection"></a>
#### `POST /api/v1/field-inspections/{fieldInspectionId}/completion`

Complete a field inspection.

**Access** — Bearer token.

| Parameter | In | Required | Type | Description |
| --- | --- | --- | --- | --- |
| `fieldInspectionId` | path | Yes | integer (int64) | Field inspection id. |

**Request body** — `application/json`, [CompleteFieldInspectionResource](#resource-completefieldinspectionresource) (required).

**Example request**

```http
POST /api/v1/field-inspections/1/completion
Authorization: Bearer <access-token>
Content-Type: application/json

{
  "findings": "Leaf damage on the northern edge."
}
```

| Status | Meaning | Response |
| --- | --- | --- |
| `200` | Inspection completed | `application/json` · [FieldInspectionResource](#resource-fieldinspectionresource) |
| `400` | Invalid input data | See [error responses](#error-responses). |
| `404` | Field inspection not found | See [error responses](#error-responses). |
| `409` | The inspection is already completed | See [error responses](#error-responses). |

**Example response** — `200 OK`

```json
{
  "id": 1,
  "pestReportId": 1,
  "plotId": 1,
  "agronomistId": 1,
  "scheduledAt": "2026-11-20T15:00:00Z",
  "status": "SCHEDULED",
  "findings": "Leaf damage on the northern edge.",
  "completedAt": "2026-11-20T15:00:00Z"
}
```

<a id="op-getallpestreportsbyplotid"></a>
#### `GET /api/v1/pest-reports`

Get all pest reports by plot ID.

**Access** — Bearer token.

| Parameter | In | Required | Type | Description |
| --- | --- | --- | --- | --- |
| `plotId` | query | Yes | integer (int64) | Plot id. |

**Example request**

```http
GET /api/v1/pest-reports?plotId=1
Authorization: Bearer <access-token>
```

| Status | Meaning | Response |
| --- | --- | --- |
| `200` | Pest reports retrieved | `application/json` · array of [PestReportResource](#resource-pestreportresource) |

**Example response** — `200 OK`

```json
[
  {
    "id": 1,
    "plotId": 1,
    "reporterId": 1,
    "description": "Example record",
    "severity": "LOW",
    "status": "PENDING"
  }
]
```

<a id="op-recordpestreport"></a>
#### `POST /api/v1/pest-reports`

Record a pest report.

**Access** — Bearer token.

**Request body** — `application/json`, [RecordPestReportResource](#resource-recordpestreportresource) (required).

**Example request**

```http
POST /api/v1/pest-reports
Authorization: Bearer <access-token>
Content-Type: application/json

{
  "plotId": 1,
  "reporterId": 1,
  "description": "Example record",
  "severity": "LOW"
}
```

| Status | Meaning | Response |
| --- | --- | --- |
| `201` | Pest report recorded | `application/json` · [PestReportResource](#resource-pestreportresource) |
| `400` | Invalid input data | See [error responses](#error-responses). |
| `404` | Plot not found | See [error responses](#error-responses). |

**Example response** — `201 Created`

```json
{
  "id": 1,
  "plotId": 1,
  "reporterId": 1,
  "description": "Example record",
  "severity": "LOW",
  "status": "PENDING"
}
```

<a id="op-deletepestreport"></a>
#### `DELETE /api/v1/pest-reports/{pestReportId}`

Delete a pest report.

**Access** — Bearer token.

| Parameter | In | Required | Type | Description |
| --- | --- | --- | --- | --- |
| `pestReportId` | path | Yes | integer (int64) | Pest report id. |

**Example request**

```http
DELETE /api/v1/pest-reports/1
Authorization: Bearer <access-token>
```

| Status | Meaning | Response |
| --- | --- | --- |
| `200` | Pest report deleted | `application/json` · [MessageResource](#resource-messageresource) |
| `404` | Pest report not found | See [error responses](#error-responses). |

**Example response** — `200 OK`

```json
{
  "message": "Pest report with ID 1 successfully deleted."
}
```

<a id="op-getpestreportbyid"></a>
#### `GET /api/v1/pest-reports/{pestReportId}`

Get a pest report by ID.

**Access** — Bearer token.

| Parameter | In | Required | Type | Description |
| --- | --- | --- | --- | --- |
| `pestReportId` | path | Yes | integer (int64) | Pest report id. |

**Example request**

```http
GET /api/v1/pest-reports/1
Authorization: Bearer <access-token>
```

| Status | Meaning | Response |
| --- | --- | --- |
| `200` | Pest report found | `application/json` · [PestReportResource](#resource-pestreportresource) |
| `404` | Pest report not found | See [error responses](#error-responses). |

**Example response** — `200 OK`

```json
{
  "id": 1,
  "plotId": 1,
  "reporterId": 1,
  "description": "Example record",
  "severity": "LOW",
  "status": "PENDING"
}
```

<a id="op-getregionalbulletinsbyregion"></a>
#### `GET /api/v1/regional-bulletins`

Get regional bulletins by region.

**Access** — Bearer token.

| Parameter | In | Required | Type | Description |
| --- | --- | --- | --- | --- |
| `region` | query | Yes | string | Region. |

**Example request**

```http
GET /api/v1/regional-bulletins?region=Jun%C3%ADn
Authorization: Bearer <access-token>
```

| Status | Meaning | Response |
| --- | --- | --- |
| `200` | Regional bulletins retrieved | `application/json` · array of [RegionalBulletinResource](#resource-regionalbulletinresource) |

**Example response** — `200 OK`

```json
[
  {
    "id": 1,
    "agronomistId": 1,
    "region": "Junín",
    "title": "Example observation",
    "content": "Monitor the crop after heavy rainfall.",
    "publishedAt": "2026-11-20T15:00:00Z"
  }
]
```

<a id="op-publishregionalbulletin"></a>
#### `POST /api/v1/regional-bulletins`

Publish a regional bulletin.

**Access** — Bearer token.

**Request body** — `application/json`, [PublishRegionalBulletinResource](#resource-publishregionalbulletinresource) (required).

**Example request**

```http
POST /api/v1/regional-bulletins
Authorization: Bearer <access-token>
Content-Type: application/json

{
  "agronomistId": 1,
  "region": "Junín",
  "title": "Example observation",
  "content": "Monitor the crop after heavy rainfall."
}
```

| Status | Meaning | Response |
| --- | --- | --- |
| `201` | Bulletin published | `application/json` · [RegionalBulletinResource](#resource-regionalbulletinresource) |
| `400` | Invalid input data | See [error responses](#error-responses). |

**Example response** — `201 Created`

```json
{
  "id": 1,
  "agronomistId": 1,
  "region": "Junín",
  "title": "Example observation",
  "content": "Monitor the crop after heavy rainfall.",
  "publishedAt": "2026-11-20T15:00:00Z"
}
```

<a id="op-getsatelliteobservationsbyplotid"></a>
#### `GET /api/v1/satellite-observations`

Get satellite observations by plot ID.

**Access** — Bearer token.

| Parameter | In | Required | Type | Description |
| --- | --- | --- | --- | --- |
| `plotId` | query | Yes | integer (int64) | Plot id. |

**Example request**

```http
GET /api/v1/satellite-observations?plotId=1
Authorization: Bearer <access-token>
```

| Status | Meaning | Response |
| --- | --- | --- |
| `200` | Satellite observations retrieved | `application/json` · array of [SatelliteObservationResource](#resource-satelliteobservationresource) |

**Example response** — `200 OK`

```json
[
  {
    "id": 1,
    "plotId": 1,
    "capturedAt": "2026-11-20T15:00:00Z",
    "source": "AgroMonitoring",
    "ndviMean": 1.0,
    "ndwiMean": 1.0,
    "cloudCoveragePercent": 1.0,
    "surfaceTempKelvin": 1.0
  }
]
```

<a id="op-importsatelliteobservation"></a>
#### `POST /api/v1/satellite-observations/imports`

Import a satellite observation.

DATE_RANGE requires start and end. LATEST searches the configured archive and takes no dates.

Use `LATEST` for the most recent usable observation. For `DATE_RANGE` provide `start` and `end`.

**Access** — Bearer token.

**Request body** — `application/json`, [ImportSatelliteObservationResource](#resource-importsatelliteobservationresource) (required).

**Example request**

```http
POST /api/v1/satellite-observations/imports
Authorization: Bearer <access-token>
Content-Type: application/json

{
  "plotId": 13,
  "mode": "LATEST"
}
```

| Status | Meaning | Response |
| --- | --- | --- |
| `200` | Observation imported | `application/json` · [SatelliteObservationResource](#resource-satelliteobservationresource) |
| `400` | Invalid request body, plot ID or dates | See [error responses](#error-responses). |
| `404` | Plot unavailable to the requester, or no usable captures found | See [error responses](#error-responses). |
| `409` | Monitoring polygon missing or changed during import | See [error responses](#error-responses). |

**Example response** — `200 OK`

```json
{
  "id": 1,
  "plotId": 1,
  "capturedAt": "2026-11-20T15:00:00Z",
  "source": "AgroMonitoring",
  "ndviMean": 1.0,
  "ndwiMean": 1.0,
  "cloudCoveragePercent": 1.0,
  "surfaceTempKelvin": 1.0
}
```

Example body for `DATE_RANGE`.

```json
{
  "plotId": 13,
  "mode": "DATE_RANGE",
  "start": "2026-11-01T00:00:00Z",
  "end": "2026-11-20T23:59:59Z"
}
```

<a id="op-legacylatestimport"></a>
#### `POST /api/v1/satellite-observations/imports/latest`

Import the latest satellite observation (legacy).

Compatibility route. Send the LATEST mode to the unified import endpoint in new integrations.

**Access** — Bearer token.

**Request body** — `application/json`, [RequestSatelliteObservationImportResource](#resource-requestsatelliteobservationimportresource) (required).

**Example request**

```http
POST /api/v1/satellite-observations/imports/latest
Authorization: Bearer <access-token>
Content-Type: application/json

{
  "plotId": 13
}
```

| Status | Meaning | Response |
| --- | --- | --- |
| `200` | OK | `application/json` · [SatelliteObservationResource](#resource-satelliteobservationresource) |
| `400` | Invalid request data | See [error responses](#error-responses). |
| `404` | Resource not found | See [error responses](#error-responses). |
| `409` | Operation conflicts with the current resource state | See [error responses](#error-responses). |

**Example response** — `200 OK`

```json
{
  "id": 1,
  "plotId": 1,
  "capturedAt": "2026-11-20T15:00:00Z",
  "source": "AgroMonitoring",
  "ndviMean": 1.0,
  "ndwiMean": 1.0,
  "cloudCoveragePercent": 1.0,
  "surfaceTempKelvin": 1.0
}
```

<a id="op-getsatelliteimagery"></a>
#### `GET /api/v1/satellite-observations/{observationId}/imagery`

Get available image layers for the exact saved capture.

**Access** — Bearer token.

| Parameter | In | Required | Type | Description |
| --- | --- | --- | --- | --- |
| `observationId` | path | Yes | integer (int64) | Observation id. |
| `plotId` | query | Yes | integer (int64) | Plot of the observation |

**Example request**

```http
GET /api/v1/satellite-observations/1/imagery?plotId=1
Authorization: Bearer <access-token>
```

| Status | Meaning | Response |
| --- | --- | --- |
| `200` | Layers retrieved | `application/json` · [SatelliteImageryResource](#resource-satelliteimageryresource) |
| `404` | Observation or plot unavailable to the requester | See [error responses](#error-responses). |

**Example response** — `200 OK`

```json
{
  "observationId": 1,
  "plotId": 1,
  "capturedAt": "2026-11-20T15:00:00Z",
  "source": "AgroMonitoring",
  "availableIndices": [
    "NDVI"
  ]
}
```

<a id="op-getsatelliteimagerytile"></a>
#### `GET /api/v1/satellite-observations/{observationId}/imagery/{index}/{zoom}/{x}/{y}`

Get one original satellite index tile; indices are NDVI and NDWI.

Matches the saved capture date and satellite. Credentials are never returned.

Save the response body as a PNG tile.

**Access** — Bearer token.

| Parameter | In | Required | Type | Description |
| --- | --- | --- | --- | --- |
| `observationId` | path | Yes | integer (int64) | Observation id. |
| `plotId` | query | Yes | integer (int64) | Plot id. |
| `index` | path | Yes | string | Index. Constraints: values `NDVI`, `NDWI`. |
| `zoom` | path | Yes | integer (int32) | Zoom. |
| `x` | path | Yes | integer (int32) | X. |
| `y` | path | Yes | integer (int32) | Y. |

**Example request**

```http
GET /api/v1/satellite-observations/1/imagery/NDVI/13/2384/4373?plotId=1
Authorization: Bearer <access-token>
```

| Status | Meaning | Response |
| --- | --- | --- |
| `200` | PNG tile | `image/png` · binary payload |
| `400` | Invalid tile coordinates | See [error responses](#error-responses). |
| `404` | Tile or observation not found | See [error responses](#error-responses). |
| `500` | The satellite provider failed | See [error responses](#error-responses). |

**Example response** — `200 OK`, `Content-Type: image/png`. The body contains the file bytes.

<a id="op-gettechnicalprescriptionsbyplotid"></a>
#### `GET /api/v1/technical-prescriptions`

Get technical prescriptions by plot ID.

**Access** — Bearer token.

| Parameter | In | Required | Type | Description |
| --- | --- | --- | --- | --- |
| `plotId` | query | Yes | integer (int64) | Plot id. |

**Example request**

```http
GET /api/v1/technical-prescriptions?plotId=1
Authorization: Bearer <access-token>
```

| Status | Meaning | Response |
| --- | --- | --- |
| `200` | Technical prescriptions retrieved | `application/json` · array of [TechnicalPrescriptionResource](#resource-technicalprescriptionresource) |

**Example response** — `200 OK`

```json
[
  {
    "id": 1,
    "pestReportId": 1,
    "plotId": 1,
    "agronomistId": 1,
    "product": "Agronomic treatment",
    "dosage": "Follow the approved product label.",
    "instructions": "Reassess the plot in seven days.",
    "applicationDate": "2026-11-20",
    "status": "ISSUED",
    "appliedAt": "2026-11-20T15:00:00Z"
  }
]
```

<a id="op-issuetechnicalprescription"></a>
#### `POST /api/v1/technical-prescriptions`

Issue a technical prescription.

**Access** — Bearer token.

**Request body** — `application/json`, [IssueTechnicalPrescriptionResource](#resource-issuetechnicalprescriptionresource) (required).

**Example request**

```http
POST /api/v1/technical-prescriptions
Authorization: Bearer <access-token>
Content-Type: application/json

{
  "pestReportId": 1,
  "agronomistId": 1,
  "product": "Agronomic treatment",
  "dosage": "Follow the approved product label.",
  "instructions": "Reassess the plot in seven days.",
  "applicationDate": "2026-11-20"
}
```

| Status | Meaning | Response |
| --- | --- | --- |
| `201` | Prescription issued | `application/json` · [TechnicalPrescriptionResource](#resource-technicalprescriptionresource) |
| `400` | Invalid input data | See [error responses](#error-responses). |
| `404` | Field inspection not found | See [error responses](#error-responses). |

**Example response** — `201 Created`

```json
{
  "id": 1,
  "pestReportId": 1,
  "plotId": 1,
  "agronomistId": 1,
  "product": "Agronomic treatment",
  "dosage": "Follow the approved product label.",
  "instructions": "Reassess the plot in seven days.",
  "applicationDate": "2026-11-20",
  "status": "ISSUED",
  "appliedAt": "2026-11-20T15:00:00Z"
}
```

<a id="op-gettechnicalprescriptionbyid"></a>
#### `GET /api/v1/technical-prescriptions/{technicalPrescriptionId}`

Get a technical prescription by ID.

**Access** — Bearer token.

| Parameter | In | Required | Type | Description |
| --- | --- | --- | --- | --- |
| `technicalPrescriptionId` | path | Yes | integer (int64) | Technical prescription id. |

**Example request**

```http
GET /api/v1/technical-prescriptions/1
Authorization: Bearer <access-token>
```

| Status | Meaning | Response |
| --- | --- | --- |
| `200` | Technical prescription found | `application/json` · [TechnicalPrescriptionResource](#resource-technicalprescriptionresource) |
| `404` | Technical prescription not found | See [error responses](#error-responses). |

**Example response** — `200 OK`

```json
{
  "id": 1,
  "pestReportId": 1,
  "plotId": 1,
  "agronomistId": 1,
  "product": "Agronomic treatment",
  "dosage": "Follow the approved product label.",
  "instructions": "Reassess the plot in seven days.",
  "applicationDate": "2026-11-20",
  "status": "ISSUED",
  "appliedAt": "2026-11-20T15:00:00Z"
}
```

<a id="op-registertechnicalprescriptionapplication"></a>
#### `POST /api/v1/technical-prescriptions/{technicalPrescriptionId}/application`

Register the application of a technical prescription.

**Access** — Bearer token.

| Parameter | In | Required | Type | Description |
| --- | --- | --- | --- | --- |
| `technicalPrescriptionId` | path | Yes | integer (int64) | Technical prescription id. |

**Example request**

```http
POST /api/v1/technical-prescriptions/1/application
Authorization: Bearer <access-token>
```

| Status | Meaning | Response |
| --- | --- | --- |
| `200` | Prescription application registered | `application/json` · [TechnicalPrescriptionResource](#resource-technicalprescriptionresource) |
| `404` | Technical prescription not found | See [error responses](#error-responses). |
| `409` | The prescription is already applied | See [error responses](#error-responses). |

**Example response** — `200 OK`

```json
{
  "id": 1,
  "pestReportId": 1,
  "plotId": 1,
  "agronomistId": 1,
  "product": "Agronomic treatment",
  "dosage": "Follow the approved product label.",
  "instructions": "Reassess the plot in seven days.",
  "applicationDate": "2026-11-20",
  "status": "ISSUED",
  "appliedAt": "2026-11-20T15:00:00Z"
}
```

### Certification

<a id="op-getharvestbatchesbycooperativeid"></a>
#### `GET /api/v1/harvest-batches`

Get the harvest batches of a cooperative.

Batches of the cooperative with their grading and certificate state. The director sees every batch; a producer only sees the batches of his members.

**Access** — Bearer token.

| Parameter | In | Required | Type | Description |
| --- | --- | --- | --- | --- |
| `cooperativeId` | query | Yes | integer (int64) | Cooperative unique identifier |

**Example request**

```http
GET /api/v1/harvest-batches?cooperativeId=1
Authorization: Bearer <access-token>
```

| Status | Meaning | Response |
| --- | --- | --- |
| `200` | Batches retrieved | `application/json` · array of [HarvestBatchEntryResponse](#resource-harvestbatchentryresponse) |
| `400` | Invalid cooperative id | See [error responses](#error-responses). |

**Example response** — `200 OK`

```json
[
  {
    "batch": {
      "id": 1,
      "batchCode": "LOT-2026-001",
      "cooperativeId": 1,
      "memberId": 1,
      "plotId": 1,
      "cropType": "ANDEAN_POTATO",
      "harvestedOn": "2026-11-20",
      "registeredAt": "2026-11-20T15:00:00Z",
      "status": "ACTIVE",
      "netWeightKg": 1.0,
      "sampleIdentifier": "SAMPLE-2026-001",
      "sampleWeightKg": 1.0,
      "firstCaliberPercentage": 1.0,
      "secondCaliberPercentage": 1.0,
      "thirdCaliberPercentage": 1.0,
      "pestDamagePercentage": 1.0,
      "coffeeCuppingScore": 1.0,
      "coffeeFermentDefect": true,
      "qualityScore": 1.0,
      "qualityCategory": "STANDARD"
    },
    "certificate": {
      "id": 1,
      "certificateNumber": "CERT-2026-001",
      "harvestBatchId": 1,
      "qualityCategory": "STANDARD",
      "certificateHash": "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa",
      "issuedByUserId": 1,
      "issuedAt": "2026-11-20T15:00:00Z",
      "status": "ACTIVE"
    }
  }
]
```

<a id="op-registerharvestbatch"></a>
#### `POST /api/v1/harvest-batches`

Register a harvest batch.

The director of the cooperative registers a batch delivered by one of its members.

**Access** — Bearer token.

**Request body** — `application/json`, [RegisterHarvestBatchResource](#resource-registerharvestbatchresource) (required).

**Example request**

```http
POST /api/v1/harvest-batches
Authorization: Bearer <access-token>
Content-Type: application/json

{
  "batchCode": "LOT-2026-001",
  "cooperativeId": 1,
  "memberId": 1,
  "plotId": 1,
  "cropType": "ANDEAN_POTATO",
  "harvestedOn": "2026-11-20"
}
```

| Status | Meaning | Response |
| --- | --- | --- |
| `201` | Batch registered | `application/json` · [HarvestBatchResource](#resource-harvestbatchresource) |
| `400` | Invalid input data | See [error responses](#error-responses). |
| `403` | The user does not direct the cooperative | See [error responses](#error-responses). |
| `409` | Batch code already registered | See [error responses](#error-responses). |
| `422` | The plot or the member does not belong to the cooperative | See [error responses](#error-responses). |

**Example response** — `201 Created`

```json
{
  "id": 1,
  "batchCode": "LOT-2026-001",
  "cooperativeId": 1,
  "memberId": 1,
  "plotId": 1,
  "cropType": "ANDEAN_POTATO",
  "harvestedOn": "2026-11-20",
  "registeredAt": "2026-11-20T15:00:00Z",
  "status": "ACTIVE",
  "netWeightKg": 1.0,
  "sampleIdentifier": "SAMPLE-2026-001",
  "sampleWeightKg": 1.0,
  "firstCaliberPercentage": 1.0,
  "secondCaliberPercentage": 1.0,
  "thirdCaliberPercentage": 1.0,
  "pestDamagePercentage": 1.0,
  "coffeeCuppingScore": 1.0,
  "coffeeFermentDefect": true,
  "qualityScore": 1.0,
  "qualityCategory": "STANDARD"
}
```

<a id="op-getharvestbatchbyid"></a>
#### `GET /api/v1/harvest-batches/{harvestBatchId}`

Get a harvest batch by ID.

**Access** — Bearer token.

| Parameter | In | Required | Type | Description |
| --- | --- | --- | --- | --- |
| `harvestBatchId` | path | Yes | integer (int64) | Harvest batch id. |

**Example request**

```http
GET /api/v1/harvest-batches/1
Authorization: Bearer <access-token>
```

| Status | Meaning | Response |
| --- | --- | --- |
| `200` | Batch found | `application/json` · [HarvestBatchResource](#resource-harvestbatchresource) |
| `404` | Batch not found | See [error responses](#error-responses). |

**Example response** — `200 OK`

```json
{
  "id": 1,
  "batchCode": "LOT-2026-001",
  "cooperativeId": 1,
  "memberId": 1,
  "plotId": 1,
  "cropType": "ANDEAN_POTATO",
  "harvestedOn": "2026-11-20",
  "registeredAt": "2026-11-20T15:00:00Z",
  "status": "ACTIVE",
  "netWeightKg": 1.0,
  "sampleIdentifier": "SAMPLE-2026-001",
  "sampleWeightKg": 1.0,
  "firstCaliberPercentage": 1.0,
  "secondCaliberPercentage": 1.0,
  "thirdCaliberPercentage": 1.0,
  "pestDamagePercentage": 1.0,
  "coffeeCuppingScore": 1.0,
  "coffeeFermentDefect": true,
  "qualityScore": 1.0,
  "qualityCategory": "STANDARD"
}
```

<a id="op-cupcoffee"></a>
#### `POST /api/v1/harvest-batches/{harvestBatchId}/coffee-cupping`

Record a coffee cupping.

**Access** — Bearer token.

| Parameter | In | Required | Type | Description |
| --- | --- | --- | --- | --- |
| `harvestBatchId` | path | Yes | integer (int64) | Harvest batch id. |

**Request body** — `application/json`, [CupCoffeeResource](#resource-cupcoffeeresource) (required).

**Example request**

```http
POST /api/v1/harvest-batches/1/coffee-cupping
Authorization: Bearer <access-token>
Content-Type: application/json

{
  "aroma": 1.0,
  "flavor": 1.0,
  "acidity": 1.0,
  "body": 1.0,
  "totalScore": 1.0,
  "fermentDefect": true
}
```

| Status | Meaning | Response |
| --- | --- | --- |
| `200` | Batch graded | `application/json` · [HarvestBatchResource](#resource-harvestbatchresource) |
| `400` | Invalid cupping scores | See [error responses](#error-responses). |
| `404` | Batch not found | See [error responses](#error-responses). |
| `422` | The batch cannot be graded in its current state | See [error responses](#error-responses). |

**Example response** — `200 OK`

```json
{
  "id": 1,
  "batchCode": "LOT-2026-001",
  "cooperativeId": 1,
  "memberId": 1,
  "plotId": 1,
  "cropType": "ANDEAN_POTATO",
  "harvestedOn": "2026-11-20",
  "registeredAt": "2026-11-20T15:00:00Z",
  "status": "ACTIVE",
  "netWeightKg": 1.0,
  "sampleIdentifier": "SAMPLE-2026-001",
  "sampleWeightKg": 1.0,
  "firstCaliberPercentage": 1.0,
  "secondCaliberPercentage": 1.0,
  "thirdCaliberPercentage": 1.0,
  "pestDamagePercentage": 1.0,
  "coffeeCuppingScore": 1.0,
  "coffeeFermentDefect": true,
  "qualityScore": 1.0,
  "qualityCategory": "STANDARD"
}
```

<a id="op-gradepotatocalibers"></a>
#### `POST /api/v1/harvest-batches/{harvestBatchId}/potato-calibers`

Grade potato calibers.

**Access** — Bearer token.

| Parameter | In | Required | Type | Description |
| --- | --- | --- | --- | --- |
| `harvestBatchId` | path | Yes | integer (int64) | Harvest batch id. |

**Request body** — `application/json`, [GradePotatoCalibersResource](#resource-gradepotatocalibersresource) (required).

**Example request**

```http
POST /api/v1/harvest-batches/1/potato-calibers
Authorization: Bearer <access-token>
Content-Type: application/json

{
  "firstPercentage": 1.0,
  "secondPercentage": 1.0,
  "thirdPercentage": 1.0,
  "pestDamagePercentage": 1.0
}
```

| Status | Meaning | Response |
| --- | --- | --- |
| `200` | Batch graded | `application/json` · [HarvestBatchResource](#resource-harvestbatchresource) |
| `400` | Invalid caliber distribution | See [error responses](#error-responses). |
| `404` | Batch not found | See [error responses](#error-responses). |
| `422` | The batch cannot be graded in its current state | See [error responses](#error-responses). |

**Example response** — `200 OK`

```json
{
  "id": 1,
  "batchCode": "LOT-2026-001",
  "cooperativeId": 1,
  "memberId": 1,
  "plotId": 1,
  "cropType": "ANDEAN_POTATO",
  "harvestedOn": "2026-11-20",
  "registeredAt": "2026-11-20T15:00:00Z",
  "status": "ACTIVE",
  "netWeightKg": 1.0,
  "sampleIdentifier": "SAMPLE-2026-001",
  "sampleWeightKg": 1.0,
  "firstCaliberPercentage": 1.0,
  "secondCaliberPercentage": 1.0,
  "thirdCaliberPercentage": 1.0,
  "pestDamagePercentage": 1.0,
  "coffeeCuppingScore": 1.0,
  "coffeeFermentDefect": true,
  "qualityScore": 1.0,
  "qualityCategory": "STANDARD"
}
```

<a id="op-extractrepresentativesample"></a>
#### `POST /api/v1/harvest-batches/{harvestBatchId}/sample`

Extract a representative sample.

**Access** — Bearer token.

| Parameter | In | Required | Type | Description |
| --- | --- | --- | --- | --- |
| `harvestBatchId` | path | Yes | integer (int64) | Harvest batch id. |

**Request body** — `application/json`, [ExtractRepresentativeSampleResource](#resource-extractrepresentativesampleresource) (required).

**Example request**

```http
POST /api/v1/harvest-batches/1/sample
Authorization: Bearer <access-token>
Content-Type: application/json

{
  "sampleIdentifier": "SAMPLE-2026-001",
  "sampleWeightKg": 1.0
}
```

| Status | Meaning | Response |
| --- | --- | --- |
| `200` | Sample recorded | `application/json` · [HarvestBatchResource](#resource-harvestbatchresource) |
| `400` | Invalid sample data | See [error responses](#error-responses). |
| `404` | Batch not found | See [error responses](#error-responses). |
| `422` | The batch cannot be sampled in its current state | See [error responses](#error-responses). |

**Example response** — `200 OK`

```json
{
  "id": 1,
  "batchCode": "LOT-2026-001",
  "cooperativeId": 1,
  "memberId": 1,
  "plotId": 1,
  "cropType": "ANDEAN_POTATO",
  "harvestedOn": "2026-11-20",
  "registeredAt": "2026-11-20T15:00:00Z",
  "status": "ACTIVE",
  "netWeightKg": 1.0,
  "sampleIdentifier": "SAMPLE-2026-001",
  "sampleWeightKg": 1.0,
  "firstCaliberPercentage": 1.0,
  "secondCaliberPercentage": 1.0,
  "thirdCaliberPercentage": 1.0,
  "pestDamagePercentage": 1.0,
  "coffeeCuppingScore": 1.0,
  "coffeeFermentDefect": true,
  "qualityScore": 1.0,
  "qualityCategory": "STANDARD"
}
```

<a id="op-weighharvestbatch"></a>
#### `POST /api/v1/harvest-batches/{harvestBatchId}/weight`

Weigh a harvest batch.

**Access** — Bearer token.

| Parameter | In | Required | Type | Description |
| --- | --- | --- | --- | --- |
| `harvestBatchId` | path | Yes | integer (int64) | Harvest batch id. |

**Request body** — `application/json`, [WeighHarvestBatchResource](#resource-weighharvestbatchresource) (required).

**Example request**

```http
POST /api/v1/harvest-batches/1/weight
Authorization: Bearer <access-token>
Content-Type: application/json

{
  "grossWeightKg": 1.0,
  "tareKg": 1.0
}
```

| Status | Meaning | Response |
| --- | --- | --- |
| `200` | Batch weighed | `application/json` · [HarvestBatchResource](#resource-harvestbatchresource) |
| `400` | Invalid weights | See [error responses](#error-responses). |
| `404` | Batch not found | See [error responses](#error-responses). |
| `422` | The batch cannot be weighed in its current state | See [error responses](#error-responses). |

**Example response** — `200 OK`

```json
{
  "id": 1,
  "batchCode": "LOT-2026-001",
  "cooperativeId": 1,
  "memberId": 1,
  "plotId": 1,
  "cropType": "ANDEAN_POTATO",
  "harvestedOn": "2026-11-20",
  "registeredAt": "2026-11-20T15:00:00Z",
  "status": "ACTIVE",
  "netWeightKg": 1.0,
  "sampleIdentifier": "SAMPLE-2026-001",
  "sampleWeightKg": 1.0,
  "firstCaliberPercentage": 1.0,
  "secondCaliberPercentage": 1.0,
  "thirdCaliberPercentage": 1.0,
  "pestDamagePercentage": 1.0,
  "coffeeCuppingScore": 1.0,
  "coffeeFermentDefect": true,
  "qualityScore": 1.0,
  "qualityCategory": "STANDARD"
}
```

<a id="op-verify"></a>
#### `GET /api/v1/public/traceability`

Verify a quality certificate.

**Access** — Public.

| Parameter | In | Required | Type | Description |
| --- | --- | --- | --- | --- |
| `number` | query | Yes | string | Number. |
| `hash` | query | Yes | string | Hash. |

**Example request**

```http
GET /api/v1/public/traceability?number=CERT-2026-001&hash=aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa
```

| Status | Meaning | Response |
| --- | --- | --- |
| `200` | Certificate verified | `application/json` · [PublicTraceabilityResource](#resource-publictraceabilityresource) |
| `404` | Certificate not found | See [error responses](#error-responses). |

**Example response** — `200 OK`

```json
{
  "certificateNumber": "CERT-2026-001",
  "status": "ACTIVE",
  "authentic": true,
  "batchCode": "LOT-2026-001",
  "cropType": "ANDEAN_POTATO",
  "qualityCategory": "STANDARD",
  "qualityScore": 1.0,
  "plotName": "Parcela El Mirador",
  "region": "Junín",
  "seedVariety": "Huayro"
}
```

<a id="op-getqualitycertificatebynumber"></a>
#### `GET /api/v1/quality-certificates`

Get a quality certificate by number.

**Access** — Bearer token.

| Parameter | In | Required | Type | Description |
| --- | --- | --- | --- | --- |
| `certificateNumber` | query | Yes | string | Public certificate number |

**Example request**

```http
GET /api/v1/quality-certificates?certificateNumber=SQA-2026-0001
Authorization: Bearer <access-token>
```

| Status | Meaning | Response |
| --- | --- | --- |
| `200` | Certificate found | `application/json` · [QualityCertificateResource](#resource-qualitycertificateresource) |
| `404` | Certificate not found | See [error responses](#error-responses). |

**Example response** — `200 OK`

```json
{
  "id": 1,
  "certificateNumber": "CERT-2026-001",
  "harvestBatchId": 1,
  "qualityCategory": "STANDARD",
  "certificateHash": "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa",
  "issuedByUserId": 1,
  "issuedAt": "2026-11-20T15:00:00Z",
  "status": "ACTIVE"
}
```

<a id="op-issuequalitycertificate"></a>
#### `POST /api/v1/quality-certificates`

Issue a quality certificate.

The director of the cooperative seals a graded batch with a certificate and its QR code.

**Access** — Bearer token.

**Request body** — `application/json`, [IssueQualityCertificateResource](#resource-issuequalitycertificateresource) (required).

**Example request**

```http
POST /api/v1/quality-certificates
Authorization: Bearer <access-token>
Content-Type: application/json

{
  "certificateNumber": "CERT-2026-001",
  "harvestBatchId": 1,
  "issuedByUserId": 1
}
```

| Status | Meaning | Response |
| --- | --- | --- |
| `201` | Certificate issued | `application/json` · [QualityCertificateResource](#resource-qualitycertificateresource) |
| `400` | Invalid input data | See [error responses](#error-responses). |
| `403` | The user does not direct the cooperative of the batch | See [error responses](#error-responses). |
| `409` | Certificate number or batch already certified | See [error responses](#error-responses). |
| `422` | The batch has no quality score yet | See [error responses](#error-responses). |

**Example response** — `201 Created`

```json
{
  "id": 1,
  "certificateNumber": "CERT-2026-001",
  "harvestBatchId": 1,
  "qualityCategory": "STANDARD",
  "certificateHash": "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa",
  "issuedByUserId": 1,
  "issuedAt": "2026-11-20T15:00:00Z",
  "status": "ACTIVE"
}
```

<a id="op-getqualitycertificatedocument"></a>
#### `GET /api/v1/quality-certificates/{qualityCertificateId}/document`

Download a quality certificate.

Returns the PDF of the certificate with its verification QR code.

The certificate must be active. Save the response body as a PDF.

**Access** — Bearer token.

| Parameter | In | Required | Type | Description |
| --- | --- | --- | --- | --- |
| `qualityCertificateId` | path | Yes | integer (int64) | Quality certificate id. |

**Example request**

```http
GET /api/v1/quality-certificates/1/document
Authorization: Bearer <access-token>
```

| Status | Meaning | Response |
| --- | --- | --- |
| `200` | PDF document | `application/pdf` · binary payload |
| `404` | Certificate not found | See [error responses](#error-responses). |
| `409` | The certificate is not active | See [error responses](#error-responses). |

**Example response** — `200 OK`, `Content-Type: application/pdf`. The body contains the file bytes.

<a id="op-revokequalitycertificate"></a>
#### `POST /api/v1/quality-certificates/{qualityCertificateId}/revocation`

Revoke a quality certificate.

**Access** — Bearer token.

| Parameter | In | Required | Type | Description |
| --- | --- | --- | --- | --- |
| `qualityCertificateId` | path | Yes | integer (int64) | Quality certificate id. |

**Example request**

```http
POST /api/v1/quality-certificates/1/revocation
Authorization: Bearer <access-token>
```

| Status | Meaning | Response |
| --- | --- | --- |
| `200` | Certificate revoked | `application/json` · [QualityCertificateResource](#resource-qualitycertificateresource) |
| `404` | Certificate not found | See [error responses](#error-responses). |
| `422` | The certificate is already revoked | See [error responses](#error-responses). |

**Example response** — `200 OK`

```json
{
  "id": 1,
  "certificateNumber": "CERT-2026-001",
  "harvestBatchId": 1,
  "qualityCategory": "STANDARD",
  "certificateHash": "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa",
  "issuedByUserId": 1,
  "issuedAt": "2026-11-20T15:00:00Z",
  "status": "ACTIVE"
}
```

## Resource schemas

<a id="resource-addcooperativememberrequest"></a>
### AddCooperativeMemberRequest

Request payload for adding a member to a cooperative (US-18). joinedAt is optional; email links the member to the producer account that uses it (send it or userId, not both).

| Field | Type | Required | Description |
| --- | --- | --- | --- |
| `dni` | string | Yes | DNI (8 digits) Constraints: minimum length 1, pattern `\d{8}`. |
| `firstName` | string | Yes | First name Constraints: minimum length 0, maximum length 100. |
| `lastName` | string | Yes | Last name Constraints: minimum length 0, maximum length 100. |
| `community` | string | Yes | Community or hamlet Constraints: minimum length 0, maximum length 100. |
| `joinedAt` | string (date) | — | Date the member joined (optional, today by default) |
| `userId` | integer (int64) or null (int64) | — | IAM user id of the member (optional, deprecated: send email) Constraints: greater than 0. |
| `email` | string (email) or null (email) | — | Email of the producer account of the member (optional) Constraints: minimum length 0, maximum length 150. |

<a id="resource-agroclimaticalertresource"></a>
### AgroclimaticAlertResource

| Field | Type | Required | Description |
| --- | --- | --- | --- |
| `id` | integer (int64) | — | Id. |
| `title` | string | — | Title. |
| `description` | string | — | Description. |
| `severity` | string | — | Severity. Constraints: values `LOW`, `MEDIUM`, `HIGH`, `CRITICAL`. |
| `region` | string | — | Region. |
| `issuedAt` | string (date-time) | — | Issued at. |
| `source` | string | — | Source. |

<a id="resource-agronomistassignmentresponse"></a>
### AgronomistAssignmentResponse

Agronomist assigned to a plot

| Field | Type | Required | Description |
| --- | --- | --- | --- |
| `id` | integer (int64) | — | Assignment unique identifier |
| `cooperativeId` | integer (int64) | — | Cooperative that made the assignment |
| `agronomistUserId` | integer (int64) | — | Agronomist user id (frontend: advisorUserId) |
| `plotId` | integer (int64) | — | Plot id (Field Management) |
| `producerUserId` | integer (int64) | — | Owner of the plot |
| `assignedAt` | string (date-time) | — | When the current agronomist was assigned |
| `active` | boolean | — | Whether the assignment is active |
| `status` | string | — | Same as 'active', in the format the frontend uses Constraints: values `ACTIVE`, `INACTIVE`. |
| `history` | array of [AssignmentHistoryEntryResponse](#resource-assignmenthistoryentryresponse) | — | Previous agronomists of the plot |

<a id="resource-agronomistinvitationresponse"></a>
### AgronomistInvitationResponse

Invitation sent to an agronomist

| Field | Type | Required | Description |
| --- | --- | --- | --- |
| `id` | integer (int64) | — | Invitation unique identifier |
| `cooperativeId` | integer (int64) | — | Cooperative id |
| `email` | string | — | Email of the agronomist |
| `status` | string | — | Invitation status Constraints: values `PENDING`, `ACCEPTED`, `EXPIRED`. |
| `sentAt` | string (date-time) | — | When the invitation was sent |
| `agronomistUserId` | integer (int64) or null (int64) | — | IAM user id of the agronomist who accepted the invitation |

<a id="resource-assignagronomisttoplotrequest"></a>
### AssignAgronomistToPlotRequest

Request payload used by the cooperative director to assign an agronomist to a plot (US-20). producerUserId is not sent: it is read from Field Management.

| Field | Type | Required | Description |
| --- | --- | --- | --- |
| `cooperativeId` | integer (int64) | Yes | Cooperative id Constraints: greater than 0. |
| `agronomistUserId` | integer (int64) | Yes | Agronomist user id Constraints: greater than 0. |
| `plotId` | integer (int64) | Yes | Plot id (Field Management) Constraints: greater than 0. |

<a id="resource-assignmenthistoryentryresponse"></a>
### AssignmentHistoryEntryResponse

A previous agronomist of the plot

| Field | Type | Required | Description |
| --- | --- | --- | --- |
| `agronomistUserId` | integer (int64) | — | Previous agronomist user id (frontend: advisorUserId) |
| `assignedAt` | string (date-time) | — | When he was assigned |
| `endedAt` | string (date-time) | — | When he stopped attending the plot |

<a id="resource-authenticateduserresponse"></a>
### AuthenticatedUserResponse

Authenticated user and access token

| Field | Type | Required | Description |
| --- | --- | --- | --- |
| `id` | integer (int64) | — | Id. |
| `email` | string | — | Email. |
| `roles` | array of string | — | Roles. |
| `token` | string | — | Token. |
| `fullName` | string | — | Full name. |

<a id="resource-campaignledgerresponse"></a>
### CampaignLedgerResponse

Cost ledger of a crop campaign

| Field | Type | Required | Description |
| --- | --- | --- | --- |
| `id` | integer (int64) | — | Campaign ledger identifier |
| `cropCampaignId` | integer (int64) | — | Crop campaign that owns the ledger |
| `yieldUnit` | string | — | Yield unit Constraints: values `SACK`, `QUINTAL`. |
| `expectedYield` | number | — | Expected yield |
| `actualYield` | number or null | — | Actual yield, null if the harvest is not done |
| `frozen` | boolean | — | Whether the ledger accepts no more changes |
| `currency` | string | — | Currency of every amount |
| `totalInvestment` | number | — | Sum of every expense |
| `breakevenPrice` | number | — | Total investment divided by the reference yield |
| `entries` | array of [ExpenseEntryResponse](#resource-expenseentryresponse) | — | Entries. |

<a id="resource-checkoutresource"></a>
### CheckoutResource

| Field | Type | Required | Description |
| --- | --- | --- | --- |
| `planCode` | string | Yes | Plan code. Constraints: values `SEED`, `COOPERATIVE_PRO`, `TECHNICAL_ADVISOR`. |
| `billingCycle` | string | Yes | Billing cycle. Constraints: values `MONTHLY`, `ANNUAL`. |
| `simulatedOutcome` | string | — | Simulated outcome. Constraints: values `PENDING`, `COMPLETED`, `REJECTED`. |

<a id="resource-climateforecastresource"></a>
### ClimateForecastResource

| Field | Type | Required | Description |
| --- | --- | --- | --- |
| `id` | integer (int64) | — | Id. |
| `region` | string | — | Region. |
| `temperatureCelsius` | number (double) | — | Temperature celsius. |
| `rainChance` | number (double) | — | Rain chance. |
| `forecastDate` | string (date-time) | — | Forecast date. |
| `source` | string | — | Source. |

<a id="resource-completefieldinspectionresource"></a>
### CompleteFieldInspectionResource

| Field | Type | Required | Description |
| --- | --- | --- | --- |
| `findings` | string | — | Findings. |

<a id="resource-confirmpaymentrequest"></a>
### ConfirmPaymentRequest

Mercado Pago payment to confirm

| Field | Type | Required | Description |
| --- | --- | --- | --- |
| `paymentId` | string | Yes | payment_id received in the Mercado Pago return URL Constraints: minimum length 1, pattern `\d{1,30}`. |

<a id="resource-cooperativememberresponse"></a>
### CooperativeMemberResponse

Member of a cooperative

| Field | Type | Required | Description |
| --- | --- | --- | --- |
| `id` | integer (int64) | — | Member unique identifier |
| `cooperativeId` | integer (int64) | — | Cooperative id |
| `dni` | string | — | DNI (8 digits) |
| `firstName` | string | — | First name |
| `lastName` | string | — | Last name |
| `fullName` | string | — | Full name |
| `community` | string | — | Community or hamlet |
| `joinedAt` | string (date) | — | Date the member joined |
| `active` | boolean | — | Whether the member is active |
| `userId` | integer (int64) or null (int64) | — | IAM user id of the member, if he has an account |

<a id="resource-cooperativeresponse"></a>
### CooperativeResponse

Cooperative institutional data

| Field | Type | Required | Description |
| --- | --- | --- | --- |
| `id` | integer (int64) | — | Cooperative unique identifier |
| `ruc` | string | — | RUC (11 digits) |
| `businessName` | string | — | Business name (frontend: legalName) |
| `region` | string | — | Region |
| `managerUserId` | integer (int64) | — | IAM user id of the director (frontend: directorUserId) |
| `institutionalEmail` | string | — | Institutional email |
| `legalRepresentative` | string | — | Legal representative |
| `headquartersAddress` | string | — | Headquarters address |
| `switchboardPhone` | string | — | Switchboard phone |

<a id="resource-cropcampaignresponse"></a>
### CropCampaignResponse

Crop campaign of a field plot

| Field | Type | Required | Description |
| --- | --- | --- | --- |
| `id` | integer (int64) | — | Crop campaign identifier |
| `fieldPlotId` | integer (int64) | — | Field plot where the campaign takes place |
| `season` | string | — | Season of the campaign |
| `cropType` | string | — | Crop type Constraints: values `ANDEAN_POTATO`, `SPECIALTY_COFFEE`. |
| `seedVariety` | string | — | Seed variety |
| `customSeedVariety` | boolean | — | Whether the seed variety is not in the catalog |
| `sowingDate` | string (date) | — | Sowing date, null if the crop is not sown yet |
| `status` | string | — | Campaign status Constraints: values `IN_PROGRESS`, `FINISHED`. |

<a id="resource-cupcoffeeresource"></a>
### CupCoffeeResource

| Field | Type | Required | Description |
| --- | --- | --- | --- |
| `aroma` | number | — | Aroma. |
| `flavor` | number | — | Flavor. |
| `acidity` | number | — | Acidity. |
| `body` | number | — | Body. |
| `totalScore` | number | — | Total score. |
| `fermentDefect` | boolean | — | Ferment defect. |

<a id="resource-delineateplotboundaryrequest"></a>
### DelineatePlotBoundaryRequest

GPS polygon of a field plot

| Field | Type | Required | Description |
| --- | --- | --- | --- |
| `coordinates` | array of [GeoCoordinate](#resource-geocoordinate) | — | Vertices of the polygon in order, at least 3 different points Constraints: minimum items 3. |

<a id="resource-estimatecampaignyieldrequest"></a>
### EstimateCampaignYieldRequest

Request payload to record the yield of a campaign

| Field | Type | Required | Description |
| --- | --- | --- | --- |
| `expectedYield` | number | — | Expected yield, greater than 0 |
| `actualYield` | number or null | — | Actual yield after the harvest, optional |

<a id="resource-expenseentryresponse"></a>
### ExpenseEntryResponse

Expense of a cost ledger

| Field | Type | Required | Description |
| --- | --- | --- | --- |
| `id` | integer (int64) | — | Expense identifier |
| `category` | string | — | Expense category Constraints: values `INPUTS`, `LABOR`, `FREIGHT`. |
| `description` | string | — | Input, activity or route that was paid |
| `quantity` | number | — | Quantity; for labor it is workers by days |
| `unitPrice` | number | — | Price of one unit |
| `total` | number | — | Quantity by unit price |
| `expenseDate` | string (date) | — | Date of the expense |
| `notes` | string or null | — | Optional notes |
| `clientSyncId` | string or null | — | Id the offline client gave to the expense |

<a id="resource-extractrepresentativesampleresource"></a>
### ExtractRepresentativeSampleResource

| Field | Type | Required | Description |
| --- | --- | --- | --- |
| `sampleIdentifier` | string | — | Sample identifier. |
| `sampleWeightKg` | number | — | Sample weight kg. |

<a id="resource-fieldinspectionresource"></a>
### FieldInspectionResource

| Field | Type | Required | Description |
| --- | --- | --- | --- |
| `id` | integer (int64) | — | Id. |
| `pestReportId` | integer (int64) | — | Pest report id. |
| `plotId` | integer (int64) | — | Plot id. |
| `agronomistId` | integer (int64) | — | Agronomist id. |
| `scheduledAt` | string (date-time) | — | Scheduled at. |
| `status` | string | — | Status. Constraints: values `SCHEDULED`, `COMPLETED`. |
| `findings` | string | — | Findings. |
| `completedAt` | string (date-time) | — | Completed at. |

<a id="resource-fieldplotresponse"></a>
### FieldPlotResponse

Field plot of a producer

| Field | Type | Required | Description |
| --- | --- | --- | --- |
| `id` | integer (int64) | — | Field plot identifier |
| `ownerUserId` | integer (int64) | — | Producer that owns the plot |
| `name` | string | — | Plot name |
| `region` | string | — | Region of the plot |
| `status` | string | — | Monitoring status Constraints: values `WITHOUT_POLYGON`, `ACTIVE_MONITORING`. |
| `areaHectares` | number | — | Area in hectares |
| `agroMonitoringPolygonId` | string | — | Polygon id in AgroMonitoring, null when it is not linked |
| `boundary` | array of [GeoCoordinate](#resource-geocoordinate) | — | Vertices of the polygon, empty when it is not delineated |
| `soilBaseline` | [SoilBaseline](#resource-soilbaseline) | — | Soil analysis, null when it is not recorded |
| `cooperativeId` | integer (int64) | — | Cooperative of the plot, null for an independent producer |
| `cooperativeMemberId` | integer (int64) | — | Cooperative member of the plot, null for an independent producer |

<a id="resource-geocoordinate"></a>
### GeoCoordinate

GPS point of the plot polygon

| Field | Type | Required | Description |
| --- | --- | --- | --- |
| `latitude` | number (double) | — | Latitude, from -90 to 90 |
| `longitude` | number (double) | — | Longitude, from -180 to 180 |

<a id="resource-gradepotatocalibersresource"></a>
### GradePotatoCalibersResource

| Field | Type | Required | Description |
| --- | --- | --- | --- |
| `firstPercentage` | number | — | First percentage. |
| `secondPercentage` | number | — | Second percentage. |
| `thirdPercentage` | number | — | Third percentage. |
| `pestDamagePercentage` | number | — | Pest damage percentage. |

<a id="resource-harvestbatchentryresponse"></a>
### HarvestBatchEntryResponse

Harvest batch with its grading and certificate state

| Field | Type | Required | Description |
| --- | --- | --- | --- |
| `batch` | [HarvestBatchResource](#resource-harvestbatchresource) | — | Batch. |
| `certificate` | [QualityCertificateResource](#resource-qualitycertificateresource) | — | Certificate. |

<a id="resource-harvestbatchresource"></a>
### HarvestBatchResource

| Field | Type | Required | Description |
| --- | --- | --- | --- |
| `id` | integer (int64) | — | Id. |
| `batchCode` | string | — | Batch code. |
| `cooperativeId` | integer (int64) | — | Cooperative id. |
| `memberId` | integer (int64) | — | Member id. |
| `plotId` | integer (int64) | — | Plot id. |
| `cropType` | string | — | Crop type. |
| `harvestedOn` | string (date) | — | Harvested on. |
| `registeredAt` | string (date-time) | — | Registered at. |
| `status` | string | — | Status. |
| `netWeightKg` | number | — | Net weight kg. |
| `sampleIdentifier` | string | — | Sample identifier. |
| `sampleWeightKg` | number | — | Sample weight kg. |
| `firstCaliberPercentage` | number | — | First caliber percentage. |
| `secondCaliberPercentage` | number | — | Second caliber percentage. |
| `thirdCaliberPercentage` | number | — | Third caliber percentage. |
| `pestDamagePercentage` | number | — | Pest damage percentage. |
| `coffeeCuppingScore` | number | — | Coffee cupping score. |
| `coffeeFermentDefect` | boolean | — | Coffee ferment defect. |
| `qualityScore` | number | — | Quality score. |
| `qualityCategory` | string | — | Quality category. |

<a id="resource-importclimateforecastrequest"></a>
### ImportClimateForecastRequest

Plot whose weather forecast is imported from AgroMonitoring

| Field | Type | Required | Description |
| --- | --- | --- | --- |
| `plotId` | integer (int64) | Yes | Field plot with a monitoring polygon Constraints: greater than 0. |

<a id="resource-importsatelliteobservationresource"></a>
### ImportSatelliteObservationResource

| Field | Type | Required | Description |
| --- | --- | --- | --- |
| `plotId` | integer (int64) | Yes | Plot id. Constraints: greater than 0. |
| `start` | string (date-time) | — | Required for DATE_RANGE; omit for LATEST |
| `end` | string (date-time) | — | Required for DATE_RANGE; omit for LATEST |
| `mode` | string | — | Mode. Constraints: default DATE_RANGE, values `DATE_RANGE`, `LATEST`. |

<a id="resource-inviteagronomistrequest"></a>
### InviteAgronomistRequest

Request payload for inviting an agronomist by email (US-19)

| Field | Type | Required | Description |
| --- | --- | --- | --- |
| `email` | string (email) | Yes | Email of the agronomist Constraints: minimum length 0, maximum length 150. |

<a id="resource-issuequalitycertificateresource"></a>
### IssueQualityCertificateResource

| Field | Type | Required | Description |
| --- | --- | --- | --- |
| `certificateNumber` | string | — | Certificate number. |
| `harvestBatchId` | integer (int64) | — | Harvest batch id. |
| `issuedByUserId` | integer (int64) | — | Issued by user id. |

<a id="resource-issuetechnicalprescriptionresource"></a>
### IssueTechnicalPrescriptionResource

| Field | Type | Required | Description |
| --- | --- | --- | --- |
| `pestReportId` | integer (int64) | — | Pest report id. |
| `agronomistId` | integer (int64) | — | Agronomist id. |
| `product` | string | — | Product. |
| `dosage` | string | — | Dosage. |
| `instructions` | string | — | Instructions. |
| `applicationDate` | string (date) | — | Application date. |

<a id="resource-linkcooperativememberaccountrequest"></a>
### LinkCooperativeMemberAccountRequest

Email of the producer account a member signs in with

| Field | Type | Required | Description |
| --- | --- | --- | --- |
| `email` | string (email) | Yes | Email of the producer account Constraints: minimum length 0, maximum length 150. |

<a id="resource-membercandidateresponse"></a>
### MemberCandidateResponse

Data of a producer account the director can add to the member list, read from its profile

| Field | Type | Required | Description |
| --- | --- | --- | --- |
| `userId` | integer (int64) | — | IAM user id of the producer |
| `email` | string | — | Account email |
| `firstName` | string | — | First name |
| `lastName` | string | — | Last name |
| `dni` | string or null | — | DNI, when the producer added it to his profile |
| `phoneNumber` | string or null | — | Phone number, when the producer added it |
| `sector` | string or null | — | Residential sector or community from the producer profile Constraints: maximum length 100. |
| `alreadyMember` | boolean | — | Whether the producer is already a member of this cooperative |

<a id="resource-messageresource"></a>
### MessageResource

| Field | Type | Required | Description |
| --- | --- | --- | --- |
| `message` | string | — | Message. |

<a id="resource-paymentcheckoutresponse"></a>
### PaymentCheckoutResponse

Mercado Pago checkout of a pending payment

| Field | Type | Required | Description |
| --- | --- | --- | --- |
| `reference` | string | — | Payment reference |
| `amount` | number | — | Price of the plan |
| `currency` | string | — | Currency |
| `checkoutUrl` | string (uri) | — | Mercado Pago page where the producer pays |
| `sandboxCheckoutUrl` | string (uri) or null (uri) | — | Mercado Pago test page, when available |

<a id="resource-paymentresource"></a>
### PaymentResource

| Field | Type | Required | Description |
| --- | --- | --- | --- |
| `reference` | string | — | Reference. |
| `subscriptionId` | integer (int64) | — | Subscription id. |
| `planCode` | string | — | Plan code. |
| `billingCycle` | string | — | Billing cycle. |
| `amount` | number | — | Amount. |
| `currency` | string | — | Currency. |
| `status` | string | — | Status. |
| `attemptedAt` | string (date-time) | — | Attempted at. |

<a id="resource-pestreportresource"></a>
### PestReportResource

| Field | Type | Required | Description |
| --- | --- | --- | --- |
| `id` | integer (int64) | — | Id. |
| `plotId` | integer (int64) | — | Plot id. |
| `reporterId` | integer (int64) | — | Reporter id. |
| `description` | string | — | Description. |
| `severity` | string | — | Severity. Constraints: values `LOW`, `MEDIUM`, `HIGH`, `SEVERE`. |
| `status` | string | — | Status. Constraints: values `PENDING`, `INSPECTED`, `RESOLVED`. |

<a id="resource-planresource"></a>
### PlanResource

| Field | Type | Required | Description |
| --- | --- | --- | --- |
| `code` | string | — | Code. |
| `monthlyPrice` | number | — | Monthly price. |
| `annualPrice` | number | — | Annual price. |
| `currency` | string | — | Currency. |
| `registeredPlotLimit` | integer (int32) | — | Registered plot limit. |
| `producerLimit` | integer (int32) | — | Producer limit. |
| `supervisedPlotLimit` | integer (int32) | — | Supervised plot limit. |

<a id="resource-profileresource"></a>
### ProfileResource

| Field | Type | Required | Description |
| --- | --- | --- | --- |
| `firstName` | string | Yes | First name. Constraints: minimum length 0, maximum length 100. |
| `lastName` | string | Yes | Last name. Constraints: minimum length 0, maximum length 100. |

<a id="resource-profileresponse"></a>
### ProfileResponse

Profile information response

| Field | Type | Required | Description |
| --- | --- | --- | --- |
| `id` | integer (int64) | — | Profile unique identifier |
| `userId` | integer (int64) | — | IAM user id that owns the profile |
| `firstName` | string | — | First name |
| `lastName` | string | — | Last name |
| `fullName` | string | — | Full name |
| `email` | string or null | — | Account email, read-only (owned by IAM); only shown to the owner |
| `phoneNumber` | string or null | — | Phone number; only shown to the owner |
| `photoUrl` | string | — | Profile photo URL |
| `preferredLanguage` | string | — | Interface language Constraints: values `ES`, `EN`. |
| `dni` | string or null | — | DNI, only shown to the owner of the profile |
| `sector` | string or null | — | Residential sector or community; only shown to the owner Constraints: maximum length 100. |

<a id="resource-publictraceabilityresource"></a>
### PublicTraceabilityResource

| Field | Type | Required | Description |
| --- | --- | --- | --- |
| `certificateNumber` | string | — | Certificate number. |
| `status` | string | — | Status. |
| `authentic` | boolean | — | Authentic. |
| `batchCode` | string | — | Batch code. |
| `cropType` | string | — | Crop type. |
| `qualityCategory` | string | — | Quality category. |
| `qualityScore` | number | — | Quality score. |
| `plotName` | string | — | Plot name. |
| `region` | string | — | Region. |
| `seedVariety` | string | — | Seed variety. |

<a id="resource-publishregionalbulletinresource"></a>
### PublishRegionalBulletinResource

| Field | Type | Required | Description |
| --- | --- | --- | --- |
| `agronomistId` | integer (int64) | — | Agronomist id. |
| `region` | string | — | Region. |
| `title` | string | — | Title. |
| `content` | string | — | Content. |

<a id="resource-qualitycertificateresource"></a>
### QualityCertificateResource

| Field | Type | Required | Description |
| --- | --- | --- | --- |
| `id` | integer (int64) | — | Id. |
| `certificateNumber` | string | — | Certificate number. |
| `harvestBatchId` | integer (int64) | — | Harvest batch id. |
| `qualityCategory` | string | — | Quality category. |
| `certificateHash` | string | — | Certificate hash. |
| `issuedByUserId` | integer (int64) | — | Issued by user id. |
| `issuedAt` | string (date-time) | — | Issued at. |
| `status` | string | — | Status. |

<a id="resource-reassignagronomistrequest"></a>
### ReassignAgronomistRequest

Request payload for giving the plot to another agronomist. The previous one goes to the history.

| Field | Type | Required | Description |
| --- | --- | --- | --- |
| `agronomistUserId` | integer (int64) | Yes | New agronomist user id Constraints: greater than 0. |

<a id="resource-reconcilecheckoutresource"></a>
### ReconcileCheckoutResource

| Field | Type | Required | Description |
| --- | --- | --- | --- |
| `reference` | string | Yes | Reference. Constraints: minimum length 1, pattern `mp-[a-f0-9-]{36}`. |

<a id="resource-recorddailylaborexpenserequest"></a>
### RecordDailyLaborExpenseRequest

Record a legacy labor expense.

| Field | Type | Required | Description |
| --- | --- | --- | --- |
| `activity` | string | Yes | Field activity. Constraints: maximum length 120. |
| `workers` | integer | Yes | Number of workers. Constraints: minimum 1. |
| `days` | integer | Yes | Working days. Constraints: minimum 1. |
| `dailyWage` | number | Yes | Wage per worker per day. |
| `expenseDate` | string (date) | Yes | Expense date. |
| `clientSyncId` | string | — | Optional offline synchronization identifier. |

<a id="resource-recordexpenseresource"></a>
### RecordExpenseResource

| Field | Type | Required | Description |
| --- | --- | --- | --- |
| `category` | string | Yes | Category. Constraints: values `INPUTS`, `LABOR`, `FREIGHT`. |
| `expenseDate` | string (date) | — | Expense date. |
| `clientSyncId` | string | — | Client sync id. |
| `inputName` | string | — | Required for INPUTS |
| `quantity` | number | — | Required for INPUTS |
| `unitPrice` | number | — | Required for INPUTS |
| `activity` | string | — | Required for LABOR |
| `workers` | integer (int32) | — | Required for LABOR |
| `days` | integer (int32) | — | Required for LABOR |
| `dailyWage` | number | — | Required for LABOR |
| `route` | string | — | Required for FREIGHT |
| `cost` | number | — | Required for FREIGHT |

<a id="resource-recordfieldfreightexpenserequest"></a>
### RecordFieldFreightExpenseRequest

Record a legacy freight expense.

| Field | Type | Required | Description |
| --- | --- | --- | --- |
| `route` | string | Yes | Route traveled. Constraints: maximum length 120. |
| `cost` | number | Yes | Freight cost. |
| `expenseDate` | string (date) | Yes | Expense date. |
| `clientSyncId` | string | — | Optional offline synchronization identifier. |

<a id="resource-recordinputexpenserequest"></a>
### RecordInputExpenseRequest

Record a legacy inputs expense.

| Field | Type | Required | Description |
| --- | --- | --- | --- |
| `inputName` | string | Yes | Purchased input. Constraints: maximum length 120. |
| `quantity` | number | Yes | Quantity. |
| `unitPrice` | number | Yes | Unit price. |
| `expenseDate` | string (date) | Yes | Expense date. |
| `clientSyncId` | string | — | Optional offline synchronization identifier. |

<a id="resource-recordpestreportresource"></a>
### RecordPestReportResource

| Field | Type | Required | Description |
| --- | --- | --- | --- |
| `plotId` | integer (int64) | — | Plot id. |
| `reporterId` | integer (int64) | — | Reporter id. |
| `description` | string | — | Description. |
| `severity` | string | — | Severity. Constraints: values `LOW`, `MEDIUM`, `HIGH`, `SEVERE`. |

<a id="resource-regionalbulletinresource"></a>
### RegionalBulletinResource

| Field | Type | Required | Description |
| --- | --- | --- | --- |
| `id` | integer (int64) | — | Id. |
| `agronomistId` | integer (int64) | — | Agronomist id. |
| `region` | string | — | Region. |
| `title` | string | — | Title. |
| `content` | string | — | Content. |
| `publishedAt` | string (date-time) | — | Published at. |

<a id="resource-registercooperativerequest"></a>
### RegisterCooperativeRequest

Request payload for registering a cooperative (US-17). The last four fields are optional.

| Field | Type | Required | Description |
| --- | --- | --- | --- |
| `ruc` | string | Yes | RUC (11 digits) Constraints: minimum length 1, pattern `\d{11}`. |
| `businessName` | string | Yes | Business name Constraints: minimum length 0, maximum length 150. |
| `region` | string | Yes | Region Constraints: minimum length 0, maximum length 100. |
| `managerUserId` | integer (int64) | Yes | IAM user id of the director Constraints: greater than 0. |
| `institutionalEmail` | string (email) | — | Institutional email (optional) Constraints: minimum length 0, maximum length 150. |
| `legalRepresentative` | string | — | Legal representative (optional) Constraints: minimum length 0, maximum length 150. |
| `headquartersAddress` | string | — | Headquarters address (optional) Constraints: minimum length 0, maximum length 255. |
| `switchboardPhone` | string | — | Switchboard phone (optional) Constraints: minimum length 0, maximum length 15. |

<a id="resource-registerfieldplotrequest"></a>
### RegisterFieldPlotRequest

Request payload to register a field plot

| Field | Type | Required | Description |
| --- | --- | --- | --- |
| `ownerUserId` | integer (int64) | — | Producer that owns the plot, it must be the authenticated user |
| `name` | string | — | Plot name, unique for the producer Constraints: maximum length 100. |
| `region` | string | — | Region of the plot Constraints: maximum length 150. |
| `areaHectares` | number | — | Declared area in hectares, zero or positive |
| `cooperativeId` | integer (int64) or null (int64) | — | Cooperative, only for a plot registered by a cooperative director |
| `cooperativeMemberId` | integer (int64) or null (int64) | — | Cooperative member, sent together with the cooperative |

<a id="resource-registerharvestbatchresource"></a>
### RegisterHarvestBatchResource

| Field | Type | Required | Description |
| --- | --- | --- | --- |
| `batchCode` | string | — | Batch code. |
| `cooperativeId` | integer (int64) | — | Cooperative id. |
| `memberId` | integer (int64) | — | Member id. |
| `plotId` | integer (int64) | — | Plot id. |
| `cropType` | string | — | Crop type. |
| `harvestedOn` | string (date) | — | Harvested on. |

<a id="resource-requestpasswordresetresource"></a>
### RequestPasswordResetResource

| Field | Type | Required | Description |
| --- | --- | --- | --- |
| `email` | string (email) | Yes | Email. Constraints: minimum length 0, maximum length 254. |

<a id="resource-requestsatelliteobservationimportresource"></a>
### RequestSatelliteObservationImportResource

Import the latest satellite observation (legacy).

| Field | Type | Required | Description |
| --- | --- | --- | --- |
| `plotId` | integer (int64) | Yes | Field plot identifier. Constraints: greater than 0. |

<a id="resource-resetpasswordresource"></a>
### ResetPasswordResource

| Field | Type | Required | Description |
| --- | --- | --- | --- |
| `token` | string | Yes | Token. Constraints: minimum length 0, maximum length 43. |
| `newPassword` | string | Yes | New password. Constraints: minimum length 0, maximum length 72. |

<a id="resource-roleresponse"></a>
### RoleResponse

Role information response

| Field | Type | Required | Description |
| --- | --- | --- | --- |
| `id` | integer (int64) | — | Role unique identifier |
| `name` | string | — | Role name Constraints: values `ROLE_FARMER`, `ROLE_COOPERATIVE_DIRECTOR`, `ROLE_AGRONOMIST`. |

<a id="resource-satelliteimageryresource"></a>
### SatelliteImageryResource

| Field | Type | Required | Description |
| --- | --- | --- | --- |
| `observationId` | integer (int64) | — | Observation id. |
| `plotId` | integer (int64) | — | Plot id. |
| `capturedAt` | string (date-time) | — | Captured at. |
| `source` | string | — | Source. |
| `availableIndices` | array of string | — | Available indices. |

<a id="resource-satelliteobservationresource"></a>
### SatelliteObservationResource

| Field | Type | Required | Description |
| --- | --- | --- | --- |
| `id` | integer (int64) | — | Id. |
| `plotId` | integer (int64) | — | Plot id. |
| `capturedAt` | string (date-time) | — | Captured at. |
| `source` | string | — | Source. |
| `ndviMean` | number (double) | — | Ndvi mean. |
| `ndwiMean` | number (double) | — | Ndwi mean. |
| `cloudCoveragePercent` | number (double) | — | Cloud coverage percent. |
| `surfaceTempKelvin` | number (double) | — | Surface temp kelvin. |

<a id="resource-schedulefieldinspectionresource"></a>
### ScheduleFieldInspectionResource

| Field | Type | Required | Description |
| --- | --- | --- | --- |
| `pestReportId` | integer (int64) | — | Pest report id. |
| `agronomistId` | integer (int64) | — | Agronomist id. |
| `scheduledAt` | string (date-time) | — | Scheduled at. |

<a id="resource-signinrequest"></a>
### SignInRequest

Credentials used to sign in

| Field | Type | Required | Description |
| --- | --- | --- | --- |
| `email` | string (email) | Yes | Email. Constraints: minimum length 0, maximum length 254. |
| `password` | string | Yes | Password. Constraints: minimum length 1, request only. |

<a id="resource-signuprequest"></a>
### SignUpRequest

Account and initial profile data

| Field | Type | Required | Description |
| --- | --- | --- | --- |
| `email` | string (email) | Yes | Email. Constraints: minimum length 0, maximum length 254. |
| `password` | string | Yes | Password. Constraints: minimum length 8, maximum length 72, request only. |
| `roles` | array of string | Yes | Roles. Constraints: minimum items 1, maximum items 1, pattern `ROLE_FARMER&#124;ROLE_COOPERATIVE_DIRECTOR&#124;ROLE_AGRONOMIST`. |
| `profile` | [ProfileResource](#resource-profileresource) | Yes | Profile. |

<a id="resource-soilbaseline"></a>
### SoilBaseline

Initial soil analysis of a field plot

| Field | Type | Required | Description |
| --- | --- | --- | --- |
| `ph` | number | — | Soil pH, from 0 to 14 |
| `texture` | string | — | Soil texture Constraints: values `SANDY`, `LOAMY`, `CLAY`, `SILTY`, `SANDY_LOAM`, `CLAY_LOAM`. |
| `organicMatterPercentage` | number | — | Organic matter, from 0 to 100 % |
| `recordedAt` | string (date) | — | Date of the analysis, not in the future |

<a id="resource-startcropcampaignrequest"></a>
### StartCropCampaignRequest

Request payload to start a crop campaign

| Field | Type | Required | Description |
| --- | --- | --- | --- |
| `fieldPlotId` | integer (int64) | — | Field plot where the campaign takes place |
| `season` | string | — | Season, YYYY-I or YYYY-II Constraints: pattern `^\d{4}-(I&#124;II)$`. |
| `cropType` | string | — | Crop type Constraints: values `ANDEAN_POTATO`, `SPECIALTY_COFFEE`. |
| `seedVariety` | string | — | Seed variety Constraints: maximum length 60. |
| `customSeedVariety` | boolean | — | Whether the producer typed a variety that is not in the catalog |
| `sowingDate` | string (date) or null (date) | — | Sowing date, optional |

<a id="resource-startpaymentcheckoutrequest"></a>
### StartPaymentCheckoutRequest

Plan to pay with Mercado Pago

| Field | Type | Required | Description |
| --- | --- | --- | --- |
| `planCode` | string | Yes | Plan to pay Constraints: values `SEED`, `COOPERATIVE_PRO`, `TECHNICAL_ADVISOR`. |
| `billingCycle` | string | Yes | Billing cycle Constraints: values `MONTHLY`, `ANNUAL`. |

<a id="resource-subscriptionresource"></a>
### SubscriptionResource

| Field | Type | Required | Description |
| --- | --- | --- | --- |
| `id` | integer (int64) | — | Id. |
| `planCode` | string | — | Plan code. |
| `billingCycle` | string | — | Billing cycle. |
| `status` | string | — | Status. |
| `startDate` | string (date) | — | Start date. |
| `endDate` | string (date) | — | End date. |

<a id="resource-technicalprescriptionresource"></a>
### TechnicalPrescriptionResource

| Field | Type | Required | Description |
| --- | --- | --- | --- |
| `id` | integer (int64) | — | Id. |
| `pestReportId` | integer (int64) | — | Pest report id. |
| `plotId` | integer (int64) | — | Plot id. |
| `agronomistId` | integer (int64) | — | Agronomist id. |
| `product` | string | — | Product. |
| `dosage` | string | — | Dosage. |
| `instructions` | string | — | Instructions. |
| `applicationDate` | string (date) | — | Application date. |
| `status` | string | — | Status. Constraints: values `ISSUED`, `APPLIED`. |
| `appliedAt` | string (date-time) | — | Applied at. |

<a id="resource-updatecooperativerequest"></a>
### UpdateCooperativeRequest

Request payload for updating the institutional data of a cooperative. All fields are required.

| Field | Type | Required | Description |
| --- | --- | --- | --- |
| `ruc` | string | Yes | RUC (11 digits) Constraints: minimum length 1, pattern `\d{11}`. |
| `businessName` | string | Yes | Business name Constraints: minimum length 0, maximum length 150. |
| `region` | string | Yes | Region Constraints: minimum length 0, maximum length 100. |
| `institutionalEmail` | string (email) | Yes | Institutional email Constraints: minimum length 0, maximum length 150. |
| `legalRepresentative` | string | Yes | Legal representative Constraints: minimum length 0, maximum length 150. |
| `headquartersAddress` | string | Yes | Headquarters address Constraints: minimum length 0, maximum length 255. |
| `switchboardPhone` | string | Yes | Switchboard phone Constraints: minimum length 0, maximum length 15. |

<a id="resource-updatecropcampaignrequest"></a>
### UpdateCropCampaignRequest

Request payload to change a crop campaign in progress. Send at least one field.

| Field | Type | Required | Description |
| --- | --- | --- | --- |
| `cropType` | string or null | — | Crop type, optional Constraints: values `ANDEAN_POTATO`, `SPECIALTY_COFFEE`. |
| `seedVariety` | string or null | — | Seed variety, optional Constraints: maximum length 60. |
| `customSeedVariety` | boolean or null | — | Whether the seed variety is not in the catalog, used with the seed variety |
| `sowingDate` | string (date) or null (date) | — | Sowing date, optional |

<a id="resource-updateprofilerequest"></a>
### UpdateProfileRequest

Request payload for updating a profile. photoUrl and preferredLanguage are optional; when they are missing the current values are kept. Any 'email' sent is ignored (IAM owns it).

| Field | Type | Required | Description |
| --- | --- | --- | --- |
| `firstName` | string | Yes | First name Constraints: minimum length 0, maximum length 100. |
| `lastName` | string | Yes | Last name Constraints: minimum length 0, maximum length 100. |
| `phoneNumber` | string | — | Phone number Constraints: minimum length 0, maximum length 15. |
| `photoUrl` | string | — | Profile photo URL (optional) Constraints: minimum length 0, maximum length 255. |
| `preferredLanguage` | string | — | Interface language (optional) Constraints: values `ES`, `EN`, pattern `(?i)ES&#124;EN`. |
| `dni` | string | — | DNI (optional, 8 digits; an empty value removes it) Constraints: pattern `\d{8}&#124;`. |
| `sector` | string | — | Residential sector or community; omitted keeps it, blank removes it Constraints: minimum length 0, maximum length 100. |

<a id="resource-userresponse"></a>
### UserResponse

Registered IAM account

| Field | Type | Required | Description |
| --- | --- | --- | --- |
| `id` | integer (int64) | — | Id. |
| `email` | string | — | Email. |
| `roles` | array of string | — | Roles. |

<a id="resource-weighharvestbatchresource"></a>
### WeighHarvestBatchResource

| Field | Type | Required | Description |
| --- | --- | --- | --- |
| `grossWeightKg` | number | — | Gross weight kg. |
| `tareKg` | number | — | Tare kg. |
