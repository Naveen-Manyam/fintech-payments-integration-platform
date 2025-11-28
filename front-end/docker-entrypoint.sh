#!/bin/sh
# ============================================================================
# Docker Entrypoint Script for Frontend Nginx
# Substitutes environment variables in nginx configuration
# ============================================================================

set -e

# Default backend URL if not provided
BACKEND_URL=${BACKEND_URL:-http://backend:8080}

echo "Starting frontend with BACKEND_URL: $BACKEND_URL"

# Create a temporary nginx config with environment variables substituted
envsubst '${BACKEND_URL}' < /etc/nginx/conf.d/default.conf.template > /etc/nginx/conf.d/default.conf

# Test nginx configuration
nginx -t

# Start nginx
exec nginx -g 'daemon off;'
