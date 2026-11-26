// Thin wrapper around the native fetch() API.
// Every call to the Spring Boot backend goes through here, so response
// parsing and error handling stay in one place instead of being repeated
// throughout the app.
//
// Requests use a relative "/api/..." path. In development, vite.config.js
// proxies that to the backend (http://localhost:8080). In a production
// build, the frontend would need to be served in a way that makes "/api"
// reach the backend too (e.g. a reverse proxy) - not needed yet.

const BASE_URL = '/api'

async function request(path, options = {}) {
  const response = await fetch(`${BASE_URL}${path}`, {
    headers: {
      'Content-Type': 'application/json',
      ...options.headers,
    },
    ...options,
  })

  // The backend's GlobalExceptionHandler always returns a JSON body of
  // the shape { status, error, message } on failure.
  if (!response.ok) {
    let message = `Request failed (${response.status})`
    try {
      const errorBody = await response.json()
      if (errorBody && errorBody.message) {
        message = errorBody.message
      }
    } catch {
      // Response body wasn't JSON (or was empty) - fall back to the
      // generic message above.
    }
    throw new Error(message)
  }

  // Some endpoints (e.g. DELETE /api/products/{id}) return 204 No Content.
  if (response.status === 204) {
    return null
  }

  return response.json()
}

export function apiGet(path) {
  return request(path, { method: 'GET' })
}

export function apiPost(path, body) {
  return request(path, { method: 'POST', body: JSON.stringify(body) })
}

export function apiPut(path, body) {
  return request(path, { method: 'PUT', body: JSON.stringify(body) })
}

export function apiPatch(path, body) {
  return request(path, { method: 'PATCH', body: JSON.stringify(body) })
}

export function apiDelete(path) {
  return request(path, { method: 'DELETE' })
}
