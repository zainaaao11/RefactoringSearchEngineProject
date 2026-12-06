FROM maven:3.10.2-eclipse-temurin-11-noble AS build
WORKDIR /build

COPY pom.xml ./
COPY src/main/resources/jaunt1.6.0.jar /tmp/jaunt1.6.0.jar
RUN mvn -B -ntp org.apache.maven.plugins:maven-install-plugin:3.1.4:install-file \
    -Dfile=/tmp/jaunt1.6.0.jar -DgroupId=com.jaunt -DartifactId=jaunt \
    -Dversion=1.6.0 -Dpackaging=jar

COPY src/ src/
COPY META-INF/ META-INF/
COPY *.html *.js *.css *.png *.PNG web.xml stopwords_en.txt ./
RUN mvn -B -ntp verify

FROM tomcat:9.0.124-jre11-temurin-noble
WORKDIR /usr/local/tomcat
COPY --from=build /build/target/ROOT/ webapps/ROOT/
COPY --from=build /build/stopwords_en.txt ./
EXPOSE 8080
