FROM openjdk:19-jdk-alpine3.16
RUN apk add --upgrade apk-tools && apk upgrade --available && sync
EXPOSE 80
WORKDIR /app
ENV TZ=America/Bogota
COPY _#{Build.Repository.Name}#/Artifact-#{Build.Repository.Name}#/*.jar /app/app.jar
CMD java -XX:+UseG1GC \
         -XX:OnOutOfMemoryError="kill -9 %p" \
         -jar /app/app.jar