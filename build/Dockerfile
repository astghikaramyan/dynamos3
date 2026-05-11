FROM eclipse-temurin:17-jdk-alpine
VOLUME /tmp
EXPOSE 8080
COPY offer-sync-service-*.jar app.jar
COPY startup.sh startup.sh
COPY log4j2.xml log4j2.xml
RUN dos2unix startup.sh
RUN chmod +x startup.sh
ENTRYPOINT ["/bin/sh", "startup.sh"]