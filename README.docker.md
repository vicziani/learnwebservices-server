# What is LWSAPP?

This is a Spring Boot server application
that serves the web service on https://www.learnwebservices.com site.

The main purpose of this site to provide a free, public, sample SOAP webservice
for everyone. This web service is designed to long live, so it can be
used in tutorials, videos, blog posts, Stack Overflow, etc.

# How to use this image?

Starting an instance with the following command:

```shell
docker run -p 8080:8080 --name my-lwsapp vicziani/lwsapp
```

Then check the `http://localhost:8080` address!

# Configuration

The application can be configured with environment variables.

## CORS

The allowed origins of the web service (`/hello` endpoint) can be configured
with the `application.cors.allowed-origins` property,
using the `APPLICATION_CORS_ALLOWED_ORIGINS` environment variable.
Multiple origins can be separated by commas.
The default value is `http://localhost:4000`.

```shell
docker run -p 8080:8080 \
  -e APPLICATION_CORS_ALLOWED_ORIGINS=https://www.learnwebservices.com,http://localhost:4000 \
  --name my-lwsapp vicziani/lwsapp
```

## Spring Boot properties

The standard Spring Boot properties can also be used,
with the usual environment variable naming convention
(uppercase, with dots and dashes replaced by underscores).
For example, the server port and log level can be set:

```shell
docker run -p 9090:9090 \
  -e SERVER_PORT=9090 \
  -e LOGGING_LEVEL_COM_LEARNWEBSERVICES=info \
  --name my-lwsapp vicziani/lwsapp
```

For the list of the available properties see the
[Common Application Properties](https://docs.spring.io/spring-boot/appendix/application-properties/index.html)
page of the Spring Boot documentation.

# Quick reference

* **Where to find more information:**  
  https://www.learnwebservices.com/
* **Source code:**  
  https://github.com/vicziani/learnwebservices-server