# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Common Commands

### Development
```
npm run dev
```
Starts development server at http://localhost:5174 (as configured in vite.config.js)

### Build
```
npm run build
```
Creates production build in `dist/` directory

### Preview
```
npm run preview
```
Serves the production build locally at http://localhost:4173

## Project Architecture

### Key Directories
- **src/api/** - API interface layer (auth.js handles authentication)
- **src/stores/** - Pinia state management (user.js for user state)
- **src/views/** - Page components organized by role:
  - login/ - Authentication flows
  - user/ - User-facing features
  - admin/ - Admin dashboard (placeholder)
- **src/utils/** - Core utilities:
  - auth.js - Token management
  - request.js - Axios configuration

### Tech Stack
- Vue 3 (Composition API)
- Element Plus UI framework
- Pinia for state management
- Vite for build tooling

## API Configuration

### Backend Proxy
Configured in vite.config.js:
```
proxy: {
  '/api': {
    target: 'http://localhost:8081',
    changeOrigin: true
  }
}
```
All `/api` requests are proxied to the backend server running on port 8081.

## Notable Security Considerations

- Passwords are stored in plaintext (as noted in README.md)
- JWT authentication with Bearer tokens
- Role-based access control (admin/user)

## Development Notes

- Main entry: src/main.js
- Router configuration: src/router/index.js
- Global styles in src/styles/
- Alias '@' configured for src/ directory

Note: This project is designed as a graduation project with simplified security for educational purposes.

## 回答语言
- 中文