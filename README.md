# Repository for learnwebservices.com server application

This repository contains the source of the Spring Boot server application 
that serves the web service on https://www.learnwebservices.com site.

The main purpose of this site to provide a free, public, sample SOAP webservice
for everyone. This webservice is designed to long live, so it can be
used in tutorials, videos, blog posts, Stack Overflow, etc.

## Run with Maven

If you have at least 25 version of JDK installed, clone the
repository, then run the application with
the following command in the root folder of the project.

```shell
mvnw spring-boot:run
```

Then check the `http://localhost:8080` address!

## Run with Docker

If you have Docker installed run the application with the following command.
No source is needed, it will download the latest Docker image from
Docker Hub.

```shell
docker run -p 8080:8080 --name my-lwsapp vicziani/lwsapp
```

Then check the `http://localhost:8080` address!

## CI/CD

The CI/CD pipeline runs on GitHub Actions.

### On every commit

- The application is built with Maven.
- Unit and integration tests are run.
- No Docker image is built.

### On tag

- The version number is derived from the tag. The tag must follow
  [semantic versioning](https://semver.org/), e.g. `5.0.0`.
- The Maven build uses
  [CI Friendly Versions](https://maven.apache.org/maven-ci-friendly.html),
  so the version is passed to the build from the tag.
- A native Docker image is built and tagged with the version number and `latest`
  (e.g. `vicziani/lwsapp:5.0.0` and `vicziani/lwsapp:latest`).
- A JVM based Docker image is built and tagged with the version number
  and the `-jvm` suffix (e.g. `vicziani/lwsapp:5.0.0-jvm`).
- Images are pushed only to Docker Hub. The Docker Hub credentials are stored
  in GitHub Secrets as `DOCKER_HUB_USERNAME` and `DOCKER_HUB_ACCESS_TOKEN`.
- A GitHub release is created, containing the names of the images on Docker Hub.
- After the release, the application is deployed to the production environment.
  The deployment is done over SSH, the application runs with Docker Compose
  in the production environment.
  The connection details of the production server are stored in GitHub Secrets
  as `DEPLOY_HOST`, `DEPLOY_KEY` and `DEPLOY_KNOWN_HOSTS`.

## Production environment

- The application runs on a Basic Droplet on DigitalOcean.
- A DigitalOcean Cloud Firewall is created for the Droplet.
- A dedicated user is created with `sudo` privileges and key-based SSH login.
- Root login and password authentication are disabled.
- A `deploy` user is created with a separate SSH key, which can only run
  the `/usr/local/bin/deploy-app` command.
- Docker Compose runs two containers: a [SWAG](https://docs.linuxserver.io/general/swag/)
  container and the application container.
  SWAG is an nginx based reverse proxy that terminates HTTPS with an automatically
  renewed Let's Encrypt certificate and forwards the requests to the application container.
- The Docker Compose file is `/opt/lws/docker-compose.yaml`,
  the SWAG configuration is `/opt/lws/apps.learnwebservices.com.conf`.

```shell
sudo adduser --disabled-password --gecos "" deploy
echo 'deploy ALL=(root) NOPASSWD: /usr/local/bin/deploy-app' | sudo tee /etc/sudoers.d/deploy
sudo chmod 440 /etc/sudoers.d/deploy
```

```
ssh-keygen -t ed25519 -f ~/.ssh/deploy_key -C "github-actions-deploy"
```

```shell
sudo install -D -o root -g root -m 644 docker-compose.yaml /opt/lws/docker-compose.yaml
sudo install -D -o root -g root -m 644 apps.learnwebservices.com.conf /opt/lws/apps.learnwebservices.com.conf
sudo install -D -o root -g root -m 644 .env /opt/lws/.env
```


## About the author

This site was developed by István Viczián, the author of the https://www.jtechlog.hu blog.

## Licence

The source code of the SOAP server is licensed under MIT License.

See [LICENCE](LICENCE) files for details.
