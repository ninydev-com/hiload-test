FROM dunglas/frankenphp:php8.4-alpine

ARG HTTP_PROXY
ARG HTTPS_PROXY
ARG NO_PROXY
ARG PROXY_HOST
ARG PROXY_PORT

# Install system dependencies and PHP extensions
RUN apk add --no-cache \
    libpq-dev \
    rabbitmq-c-dev \
    icu-dev \
    libzip-dev

RUN install-php-extensions \
    pdo_pgsql \
    pcntl \
    intl \
    zip \
    amqp \
    opcache
    sockets \
    bcmath \
    mbstring \
    xml \
    gd \
    curl

# Install Composer
COPY --from=composer:latest /usr/bin/composer /usr/bin/composer

WORKDIR /var/www/html

# Copy project files
COPY . .

# Copy optimized PHP configuration
COPY php.ini $PHP_INI_DIR/conf.d/99-octane.ini

# Set environment for Octane
ENV OCTANE_SERVER=frankenphp

# Install dependencies
RUN composer install --no-interaction --optimize-autoloader --no-dev

# Ensure storage and cache are writable
RUN chmod -R 777 storage bootstrap/cache

# Generate Laravel caches for production
RUN php artisan config:cache && \
    php artisan route:cache && \
    php artisan view:cache

# Expose port
EXPOSE 8000

# Start FrankenPHP with Octane
CMD ["php", "artisan", "octane:start", "--server=frankenphp", "--host=0.0.0.0", "--port=8000", "--workers=20"]
