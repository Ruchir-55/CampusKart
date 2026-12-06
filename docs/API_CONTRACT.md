# CampusKart API contract

This is the contract the Android app will call. No Spring Boot service exists in this workspace. The app must show the server's real error when a route is missing. It must not invent success responses.

Firebase Authentication is the only identity provider. The backend verifies the Firebase ID token with the Firebase Admin SDK and derives the user from that token. The client never sends an owner id. Listing ownership, listing status, wishlists, inquiries, and administrator permissions are enforced on the server.

## Client configuration

The base URL is `BuildConfig.API_BASE_URL` in `app/build.gradle.kts`.

- Android emulator: `http://10.0.2.2:8080/`
- Physical phone: `http://<computer LAN IP>:8080/`

Do not commit a guessed LAN address. Cleartext HTTP is for debug builds only. Production must use HTTPS.

Every path below is relative to that base URL. Send this header on every request:

```
Authorization: Bearer <Firebase ID token>
Content-Type: application/json
```

`Content-Type` is `multipart/form-data` for create and update listing calls that include the listing part.

Missing or invalid tokens return `401`. A signed-in user who calls an admin route returns `403`.

## Error body

Non-success responses use:

```json
{ "message": "Human-readable reason" }
```

## Roles and enums

`role`: `USER`, `ADMIN`

`category`: `TEXTBOOKS`, `CALCULATORS`, `LAB_EQUIPMENT`, `STATIONERY`, `ACCESSORIES`, `OTHER`

`condition`: `NEW`, `LIKE_NEW`, `GOOD`, `FAIR`

`listingType`: `SALE`, `RENT`, `BOTH`

`status`: `AVAILABLE`, `SOLD`, `REMOVED`

`inquiryStatus`: `OPEN`, `CLOSED`

## User

```json
{
  "id": 1,
  "email": "student@college.edu",
  "displayName": "Student Name",
  "role": "USER"
}
```

### POST /api/auth/session

Creates or updates the user from the verified Firebase token. No request body. Response: User.

## Listing

```json
{
  "id": 10,
  "title": "Engineering Mathematics",
  "description": "Used for one semester.",
  "category": "TEXTBOOKS",
  "price": 350.0,
  "condition": "GOOD",
  "listingType": "BOTH",
  "rentalPrice": 50.0,
  "rentalDurationDays": 30,
  "available": true,
  "status": "AVAILABLE",
  "imageUrl": null,
  "sellerName": "Student Name",
  "owner": false
}
```

`rentalPrice` and `rentalDurationDays` are null when `listingType` is `SALE`. `owner` is true only when the token's user owns the listing. `imageUrl` is an absolute URL or null.

Write body, sent as the `listing` multipart part with content type `application/json`:

```json
{
  "title": "Engineering Mathematics",
  "description": "Used for one semester.",
  "category": "TEXTBOOKS",
  "price": 350.0,
  "condition": "GOOD",
  "listingType": "RENT",
  "rentalPrice": 50.0,
  "rentalDurationDays": 30,
  "available": true
}
```

Required on write: `title`, `description`, `category`, `price`, `condition`, `listingType`. For `RENT` and `BOTH`, `rentalPrice` and `rentalDurationDays` are required. `price` and `rentalPrice` are greater than or equal to 0. `rentalDurationDays` is a positive integer.

### GET /api/listings

Query parameters, all optional: `q`, `category`, `minPrice`, `maxPrice`.

`q` matches the title, including partial keywords. The server applies every provided filter together and returns only `AVAILABLE` listings. Response: array of Listing.

### GET /api/listings/{id}

Response: Listing. `404` when it does not exist.

### GET /api/listings/mine

Listings created by the token's user, including sold listings. Response: array of Listing.

### POST /api/listings

`multipart/form-data` with part `listing` (JSON write body) and optional part `image`. Response: Listing. The server sets the owner from the token.

### PUT /api/listings/{id}

Same multipart body as create. Owner only. Response: Listing.

### DELETE /api/listings/{id}

Owner only. Response: empty `204`.

### PATCH /api/listings/{id}/sold

Owner only. Sets `status` to `SOLD`. Response: Listing.

## Images

The optional `image` part is `image/jpeg`, `image/png`, or `image/webp`, and at most 5 MB. The server stores the file and returns `imageUrl` on the Listing. There is no separate upload route. A missing image leaves `imageUrl` null. The client must not treat a failed request as a successful upload.

## Wishlist

### GET /api/wishlist

Response: array of Listing saved by the token's user.

### POST /api/wishlist/{listingId}

Saves the listing for the token's user. Response: empty `204`. `404` when the listing does not exist.

### DELETE /api/wishlist/{listingId}

Removes that listing from the token user's wishlist. Response: empty `204`.

## Inquiries

```json
{
  "id": 3,
  "listingId": 10,
  "listingTitle": "Engineering Mathematics",
  "message": "Is this still available?",
  "rentalInterest": true,
  "requestedDurationDays": 30,
  "status": "OPEN",
  "createdAt": "2026-11-27T10:00:00Z"
}
```

Write body:

```json
{
  "listingId": 10,
  "message": "Is this still available?",
  "rentalInterest": false,
  "requestedDurationDays": null
}
```

`message` is required. `rentalInterest` is allowed when the listing type is `RENT` or `BOTH`. `requestedDurationDays` is optional and, when present, is a positive integer.

### POST /api/inquiries

Creates an inquiry from the token's user to the listing owner. A user cannot inquire on their own listing. Response: Inquiry.

### GET /api/inquiries/sent

Inquiries created by the token's user. Response: array of Inquiry.

### GET /api/inquiries/received

Inquiries for listings owned by the token's user. Response: array of Inquiry.

The server must not return an inquiry to anyone who is neither the sender nor the seller.

## Admin moderation

Both routes require `role == ADMIN`. Hiding the Android control is not sufficient. Other users receive `403`.

### GET /api/admin/listings

Response: array of Listing the administrator can review, including listings that are not in the public available feed.

### DELETE /api/admin/listings/{id}

Removes an inappropriate listing (`status` becomes `REMOVED` or the row is deleted). Response: empty `204`.
