FROM golang:1.21-alpine AS builder

ARG HTTP_PROXY
ARG HTTPS_PROXY
ARG NO_PROXY
ARG PROXY_HOST
ARG PROXY_PORT

WORKDIR /app
COPY main.go .
RUN go build -o mock-api main.go

FROM alpine:latest
WORKDIR /root/
COPY --from=builder /app/mock-api .
EXPOSE 8080
CMD ["./mock-api"]
