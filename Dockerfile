FROM tomcat:10.1-jdk21-temurin

COPY WorkConnect.war /usr/local/tomcat/webapps/WorkConnect.war

RUN mkdir -p /usr/local/tomcat/webapps/ROOT

COPY verification/ /usr/local/tomcat/webapps/ROOT/

EXPOSE 8080

CMD ["catalina.sh", "run"]