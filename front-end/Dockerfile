# ============================================================================
# Multi-stage Dockerfile for React Frontend
# Production-ready with Nginx for serving static files
# ============================================================================

# ---------- Stage 1: Build React App ----------
FROM node:20-alpine AS builder

WORKDIR /app

# Copy package files and install dependencies
COPY package*.json ./
RUN npm ci --ignore-scripts

# Copy source code
COPY . .

# Build the application
RUN npm run build

# ---------- Stage 2: Nginx Server ----------
FROM nginx:1.25-alpine AS production

# Metadata labels
LABEL maintainer="your-team@example.com"
LABEL application="fintech-payments-integration-platform"
LABEL component="frontend"
LABEL version="1.0.0"
LABEL description="FinTech Payments Integration Platform - Frontend Application"

# Install required packages and security updates
RUN apk --no-cache add curl gettext \
    && apk upgrade --no-cache

# Copy custom nginx configuration as template
COPY nginx.conf /etc/nginx/conf.d/default.conf.template

# Copy entrypoint script
COPY docker-entrypoint.sh /docker-entrypoint.sh
RUN chmod +x /docker-entrypoint.sh

# Copy built app from builder stage
COPY --from=builder /app/build /usr/share/nginx/html

# Create non-root user and set permissions
RUN addgroup -S nginx-app && adduser -S nginx-app -G nginx-app \
    && chown -R nginx-app:nginx-app /usr/share/nginx/html \
    && chown -R nginx-app:nginx-app /var/cache/nginx \
    && chown -R nginx-app:nginx-app /var/log/nginx \
    && chown -R nginx-app:nginx-app /etc/nginx/conf.d \
    && touch /var/run/nginx.pid \
    && chown -R nginx-app:nginx-app /var/run/nginx.pid

# Environment variable for backend URL
ENV BACKEND_URL=http://backend:8080

# Switch to non-root user
USER nginx-app:nginx-app

# Expose port
EXPOSE 80

# Health check
HEALTHCHECK --interval=30s --timeout=3s --start-period=10s --retries=3 \
    CMD curl -f http://localhost/health || exit 1

# Use custom entrypoint
ENTRYPOINT ["/docker-entrypoint.sh"]
