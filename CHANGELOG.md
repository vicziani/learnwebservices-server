# Changelog

## [6.0.0] - 2026-12-31

- **Breaking change**: only the `text/xml` content type is accepted, as SOAP 1.1 requires, the response is 415 for any other or missing `Content-Type`
- **Breaking change**: `Client` fault instead of `Hello null!` when the `Name` element is missing
- Error handling according to SOAP 1.1: 405 (with `Allow` header), 413, 415 HTTP status, and SOAP faults with proper fault codes and explanations
- Allow the `Content-Type` and `SOAPAction` headers in CORS requests
- `GetHandlerFilter` replaced by `SoapHttpRequestFilter`
- Set the log level to info in production (`docker-compose.yaml`)
- Documentation of the environment variables
- Deploy with Doco-CD instead of SSH, reorganize the `deploy` directory
- Regenerate the native image metadata, in the new `reachability-metadata.json` format

## [5.0.0] - 2026-12-24

- Use `@RequiredArgsConstructor` for dependency injection
- Fixing some typos
- Fixing `spring.application.name` property
- Update Java (25), Spring Boot (4.1.2), Maven (3.10.0), CXF version (4.2.4)
- Integration tests with `RestTestClient`
- Server configuration
- GitHub Actions workflow, release and deploy

## [4.0.0]

- Remove temperature converter web service
- GitHub Actions: Remove AWS deployment
- GitHub Actions: Don't create version labelled image, only dev-latest
- Move CorsProperties to the appropriate package
- Remove Sematext support, remove logging remote IP
- Use Lombok for logging
- Update Java (21), Spring Boot (3.5.7), Maven (3.9.11), CXF version (4.1.3)
- GitHub Actions: Bump actions versions, use Maven Wrapper, use Maven cache, format
- Drop linux/arm/v7 architecture
- Modernize deprecated Docker layer handling in Spring Boot
- Healthcheck in Dockerfile
- Fix jar file names and directories in Dockerfile
- Native image, using native-image-agent
- Log only shorten name
- Set the name of the application, and the max. form post size.
- New requests to http file
- New test methods, and renamed test methods

## [3.0.1]

- Use constructor injection in `LearnWebservicesApp`
- Register `CorsFilter` directly without `FilterRegistrationBean`
- Use `ForwardedHeaderFilter` instead of configuring `ServletRegistrationBean`
- Remove warnings from `Dockerfile`

## [3.0.0]

- Upgrade to Spring 3.1.0, Java 17 and CXF 4.0.1
- CXF handles the `X-Forwarded-*` headers during WSDL generation
- `.http` test file

## [2.0.1]

- Multi-platform image (`linux/amd64`, `linux/arm64`)

## [2.0.0]

- Move to Amazon Web Services
- Simplify WSDL and SOAP messages in `hello` web service, `SOAPBinding.ParameterStyle.BARE` in `HelloEndpoint`
- Remove `setPublishedEndpointUrl`, CXF detects it automatically
- Remove public and private modifiers from test classes
- Remove `SpringExtension` from test classes, `@SpringBootTest` is enough
- New test with WebTestClient
- Obvious text in `index.html`

## [1.0.4]

- Application generates correct WSDL files
- TempConverter service doesn't use embedded tags
- Dockerize
- Build with GitHub actions
- CORS support
- Downgrade to latest LTS Java version
- Log to Sematext
- Remote ip appears in the log with SLF4J MDC  
- Filter log messages by remote ip 

## [1.0.3]

- Payload logging
- Separate unit and integration tests

## [1.0.2]

- Spring Boot Actuator with `info` and `health` endpoints (with Maven build info)

## [1.0.1]

- Remove `System.out`
- Upgrade to Java 12
- Introduce Project Lombok
- JUnit 5
- 3rd party libraries version updates

## [1.0.0]

- Initial release
- Sample `hello` and `tempconverter` web services
- Unit and integration tests
- JavaScript client
- Logs requests and `User-Agent` header
- Logs to sematext
- Handles GET method with status 405 Method not allowed
- Returns hint when using bad decimal separator when calling tempconverter
