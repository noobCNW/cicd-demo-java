# cicd-demo-java
Minimal SparkJava HTTP service for CI/CD platform demos.

## Pipeline
Checkout → `mvn package` → `docker build` + `docker push $CI_IMAGE`
