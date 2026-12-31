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
- After the release, the `deploy` job writes the version number to
  `deploy/lws/docker-compose.yaml`, and commits it to the `master` branch.
  [Doco-CD](https://doco.cd/) on the production server notices the commit
  and deploys the new version. GitHub Actions has no access to the server, so a successful
  pipeline only means that the version is committed, the result of
  the deployment is in the log of Doco-CD.

## Production environment

- The application runs on a Basic Droplet on DigitalOcean.
- A DigitalOcean Cloud Firewall is created for the Droplet.
- A dedicated user is created with `sudo` privileges and key-based SSH login.
- Root login and password authentication are disabled.
- Docker Compose runs two containers: a [SWAG](https://docs.linuxserver.io/general/swag/)
  container and the application container.
  SWAG is an nginx based reverse proxy that terminates HTTPS with an automatically
  renewed Let's Encrypt certificate and forwards the requests to the application container.
- These containers are deployed by [Doco-CD](https://doco.cd/), which runs in a
  third container. It polls the `master` branch of this repository, so there is no need for
  an SSH key, open port or token for the deployment.

| File                                             | Content                                                  |
|--------------------------------------------------|----------------------------------------------------------|
| `.doco-cd.yml`                                   | Tells Doco-CD what to deploy                             |
| `deploy/lws/docker-compose.yaml`                 | SWAG and the application, deployed by Doco-CD            |
| `deploy/lws/swag/apps.learnwebservices.com.conf` | nginx configuration of SWAG, deployed by Doco-CD         |
| `deploy/doco-cd/docker-compose.yaml`             | Doco-CD itself, has to be installed and updated manually |

Any change in the `deploy/lws` directory on the `master` branch goes live within minutes,
even without a release. Doco-CD has access to the Docker socket, so whoever can push to
the `master` branch has practically root access to the server.

### Install Doco-CD

Copy `deploy/doco-cd/docker-compose.yaml` to the server, then:

```shell
sudo install -D -o root -g root -m 644 docker-compose.yaml /opt/doco-cd/docker-compose.yaml
cd /opt/doco-cd
sudo docker compose up -d
sudo docker logs -f doco-cd
```

Doco-CD starts the other containers. Repeat the same steps to update Doco-CD.

### Roll back

Revert the `Deploy <version>` commit on the `master` branch, and push it.

## About the author

This site was developed by István Viczián, the author of the https://www.jtechlog.hu blog.

## Licence

The source code of the SOAP server is licensed under MIT License.

See [LICENCE](LICENCE) files for details.
