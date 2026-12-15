FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /source
COPY backend/pom.xml ./pom.xml
RUN mvn -B -q dependency:go-offline
COPY backend/src ./src
COPY deploy/tools ./tools
RUN mvn -B -q -DskipTests package dependency:build-classpath -Dmdep.outputFile=/tmp/classpath \
 && mkdir -p /tools \
 && javac -cp "target/classes:$(cat /tmp/classpath)" -d /tools tools/*.java

FROM eclipse-temurin:17-jre-jammy
RUN groupadd --gid 10001 titanforge && useradd --uid 10001 --gid 10001 --no-create-home titanforge
WORKDIR /opt/titanforge
COPY --from=build /source/target/gym-management-1.0.0.jar app.jar
COPY --from=build /tools tools
# Extract only application libraries for the explicit fresh-demo CLI; never auto-run it.
RUN java -Djarmode=tools -jar app.jar extract --destination /opt/titanforge/extracted
USER 10001:10001
EXPOSE 8080
HEALTHCHECK --interval=30s --timeout=8s --start-period=60s --retries=3 CMD ["java","-cp","tools","Healthcheck"]
ENTRYPOINT ["java","-XX:MaxRAMPercentage=60","-jar","app.jar"]
