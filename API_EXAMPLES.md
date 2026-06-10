# API Examples

Set the base URL:

```bash
BASE_URL=http://localhost:8080
```

## Register

```bash
curl -s -X POST "$BASE_URL/api/auth/register" \
  -H "Content-Type: application/json" \
  -d '{"email":"developer@example.com","password":"strong-password","displayName":"Senior Developer"}'
```

Copy the returned `accessToken` into `TOKEN`.

## Login

```bash
curl -s -X POST "$BASE_URL/api/auth/login" \
  -H "Content-Type: application/json" \
  -d '{"email":"developer@example.com","password":"strong-password"}'
```

## Current User

```bash
curl -s "$BASE_URL/api/users/me" -H "Authorization: Bearer $TOKEN"
```

## Upload PDF

```bash
curl -s -X POST "$BASE_URL/api/documents" \
  -H "Authorization: Bearer $TOKEN" \
  -F "file=@sample.pdf"
```

## List Documents

```bash
curl -s "$BASE_URL/api/documents" -H "Authorization: Bearer $TOKEN"
```

## Ask Across All Documents

```bash
curl -s -X POST "$BASE_URL/api/chat/ask" \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"question":"Summarize the security architecture.","topK":5}'
```

## Ask Selected Documents

```bash
curl -s -X POST "$BASE_URL/api/chat/ask" \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"question":"Which database is used?","documentIds":["DOCUMENT_UUID"],"topK":3}'
```

## Chat History

```bash
curl -s "$BASE_URL/api/chat/history" -H "Authorization: Bearer $TOKEN"
```

## Delete Document

```bash
curl -i -X DELETE "$BASE_URL/api/documents/DOCUMENT_UUID" \
  -H "Authorization: Bearer $TOKEN"
```
