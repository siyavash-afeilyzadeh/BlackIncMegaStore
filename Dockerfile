# Build the existing WAR with the project's Java 25 compiler target.
FROM maven:3.10.2-eclipse-temurin-25-noble AS build

WORKDIR /workspace
COPY pom.xml .
COPY src ./src
RUN mvn --batch-mode -DskipTests package

# Official TomEE WebProfile image verified for Java 25 and TomEE 10.3.0.
FROM tomee:jre25-ubuntu-webprofile@sha256:6d0f5da45679517a654f5b2c33e24980baa91de867061a583a72f79d1f80ddfc

ENV STORE_UPLOAD_DIR=/var/lib/blackinc/uploads

RUN mkdir -p /var/lib/blackinc/uploads
COPY --from=build /workspace/target/BlackIncMegaStore.war /usr/local/tomee/webapps/ROOT.war

EXPOSE 8080

CMD ["catalina.sh", "run"]
