FROM php:8.4-fpm-alpine

ARG HTTP_PROXY
ARG HTTPS_PROXY
ARG NO_PROXY
ARG PROXY_HOST
ARG PROXY_PORT

# Install system dependencies
RUN apk add --no-cache \
    autoconf \
    build-base \
    git \
    linux-headers

# Install PHP extensions
ADD https://github.com/mlocati/docker-php-extension-installer/releases/latest/download/install-php-extensions /usr/local/bin/

RUN chmod +x /usr/local/bin/install-php-extensions && \
    install-php-extensions amqp pdo_pgsql intl zip opcache bcmath mbstring xml gd curl

# Install Composer
COPY --from=composer:latest /usr/bin/composer /usr/bin/composer

WORKDIR /var/www/html

# Copy project files
COPY . .

# Copy configuration
COPY ./php-fpm/www.conf /usr/local/etc/php-fpm.d/www.conf

# Install dependencies
RUN composer install --no-interaction --optimize-autoloader --no-dev

# Create directories and set permissions
RUN mkdir -p var/cache var/log storage/logs && \
    chmod -R 777 var storage && \
    chown -R www-data:www-data /var/www/html/var /var/www/html/storage

USER www-data

EXPOSE 9000
CMD ["php-fpm"]
