![Project Logo](assets/project_logo.png)

# Automate Kicktipp

An app to automate betting on kicktipp so I dont loose every time.

## Disclaimer

The goal is to get automated predictions going for kicktipp, but parts of the code are
kept neutral to make expansion to other platforms possible.

## Language

Despite the website "kicktipp" mainly being used by germans, this repository shall only use english vocabulary.
In the following a dictionary for domain specific words is provided:

| German                                | English             |
|---------------------------------------|---------------------|
| tippen                                | predict             |
| Tipprunde                             | prediction league   |
| Tipp-Plattform (wie z.B. kicktipp.de) | prediction platform |

## Local development

For local development, the application should be run with the spring boot profile "local". This provides some extra
capabilities that should not exist in production, like the HTTP-controller for triggering the prediction usecase
manually.

The configuration properties needed to run the application should be provided by copying the template yaml from the
application.yaml file into a new file "application-local.yaml" and filling out the values as needed.

This application uses java 21. The version is consistent in the pom.xml, Dockerfile and also in the .sdkmanrc file for
SDKMAN!. When possible, the JDK specified in the .sdkmanrc file should be used.

For running the application, you can eather use the IntelliJ run configuration "AutomateKicktippApplication" or simply
use the CLI as usual:

```bash
mvn package -DskipTests;
SPRING_PROFILES_ACTIVE=local java -jar target/automate-kicktipp.jar;
```

## Running in production

It is recommended to run the application in the built docker image. The configuration properties have to be provided as
environment variables to the container, no specific spring profile is needed.
